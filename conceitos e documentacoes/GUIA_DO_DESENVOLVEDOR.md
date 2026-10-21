# 📖 Guia do Desenvolvedor — Requisitos, Regras e Roadmap

Este guia foi estruturado para ser a sua **fonte central de consulta visual e técnica** durante o desenvolvimento do sistema **Expenses / Orçamento**.

---

## 🧭 Índice Rápido
1. [Painel Geral de Requisitos (Status Atual)](#1-painel-geral-de-requisitos)
2. [Lógica e Ciclo de Vida: Cartões e Faturas](#2-cartões-de-crédito-e-faturas-rf-04)
3. [Empréstimos e Contas a Receber](#3-empréstimos-e-contas-a-receber-rf-05)
4. [Gastos Pendentes e Fila de Revisão](#4-gastos-pendentes-e-fila-de-revisão-rf-11)
5. [Padrões Arquiteturais e Regras de Ouro](#5-padrões-arquiteturais-e-regras-de-ouro)
6. [Próximos Passos Recomendados (Ordem de Execução)](#6-próximos-passos-recomendados)

---

## 1. Painel Geral de Requisitos

| ID | Funcionalidade | Backend | Frontend | Status Geral | Observações / Pendências |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **RF-01** | **Lançamento de Transações** | ✅ | ✅ | **Concluído** | Suporte a receitas, despesas, datas e comentário. |
| **RF-02** | **Gerenciamento de Contas** | ✅ | ✅ | **Concluído** | Saldo dinâmico, cores temáticas e inativação lógica. |
| **RF-03** | **Categorização & Limites** | 🟡 | ✅ | **Em Andamento** | Falta migration `V3` (seed) e validação de tipo no backend. |
| **RF-04** | **Cartão de Crédito & Faturas** | 🟡 | ❌ | **Prioridade Alta** | Faltam endpoints de parcelamento/fatura e toda a UI. |
| **RF-05** | **Empréstimos / A Receber** | ❌ | ❌ | **Prioridade Alta** | Registro de dívidas, abatimento e quitação automática. |
| **RF-06** | **Transferência entre Contas** | 🟡 | ❌ | **Em Andamento** | Entidade existe; falta Service, Controller e Modal. |
| **RF-07** | **Dashboard Consolidado** | ✅ | 🟡 | **Em Andamento** | Faltam widgets de fatura do cartão e contas fixas do mês. |
| **RF-08** | **Extrato com Busca & Filtros** | ✅ | ✅ | **Concluído** | Infinite Scroll (24m), busca com debounce e filtros na URL. |
| **RF-09** | **Limites de Orçamento (UI)** | ✅ | ❌ | **Pendente** | Falta barra visual de progresso ("R$ 150 de R$ 400"). |
| **RF-10** | **Transações Recorrentes** | ❌ | ❌ | **Pendente** | Agendamento mensal automático de contas essenciais. |
| **RF-11** | **Gastos Pendentes (Revisão)** | ❌ | ❌ | **Pendente** | Entidade dedicada `PendingTransaction` e tela de revisão. |

---

## 2. Cartões de Crédito e Faturas (`RF-04`)

### 2.1. Regra de Negócio: Fatura de Destino (`billingMonth`)
Dada uma compra em `purchaseDate` com dia de fechamento `closingDay`:

```mermaid
flowchart TD
    A["Compra realizada (purchaseDate)"] --> B{"Dia da compra <= Dia de fechamento?"}
    B -- "Sim (<= closingDay)" --> C["Fatura do MÊS ATUAL (billingMonth)"]
    B -- "Não (> closingDay)" --> D["Fatura do MÊS SEGUINTE (billingMonth + 1)"]
```

### 2.2. Regra de Negócio: Vencimento (`dueDate`)
Dado o `billingMonth`, `closingDay` e `dueDay`:
- **Se `dueDay <= closingDay`**: O vencimento cai no **mês seguinte** ao da fatura (ex: fecha dia 27, vence dia 03 do mês seguinte).
- **Se `dueDay > closingDay`**: O vencimento cai no **mesmo mês** da fatura (ex: fecha dia 05, vence dia 15).

### 2.3. Status Derivado da Fatura
- **`PAID`**: Todas as parcelas do mês estão pagas.
- **`OPEN`**: Mês atual ou futuro com parcelas em aberto.
- **`OVERDUE`**: Mês passado com parcelas não pagas.

> [!IMPORTANT]
> **Imutabilidade de Faturas Futuras**: Faturas de meses posteriores ao atual são de **somente leitura**. O sistema deve bloquear qualquer edição ou exclusão de parcelas futuras para manter a integridade dos parcelamentos.

---

## 3. Empréstimos e Contas a Receber (`RF-05`)

Promovido ao MVP para controle das pessoas que devem dinheiro ao usuário:

```mermaid
flowchart LR
    A["Cadastrar Dívida a Receber<br/>(Devedor + Valor + Parcelas)"] --> B["Acompanhamento de Saldo Restante"]
    B --> C["Abatimento Parcial<br/>(Pagamento de qualquer valor)"]
    B --> D["Quitação Total"]
    C --> E["Crédito entra como INCOME<br/>no saldo da Conta Bancária escolhida"]
    D --> E
```

- **Entidades sugeridas**: `DebtReceivable` (devedor, valor, parcelas, status) e `DebtPayment` (pagamentos efetuados com referência à conta de destino).

---

## 4. Gastos Pendentes e Fila de Revisão (`RF-11`)

Permite lançamento rápido (apenas valor + descrição) sem travar a rotina, preparando para automação futura via webhooks de notificações do celular.

```mermaid
stateDiagram-v2
    [*] --> Pendente: Lançamento rápido ou Webhook
    Pendente --> Aprovado: Usuário aprova
    Pendente --> EditadoEAprovado: Completa conta e categoria
    Pendente --> Adiado: Fica na fila para depois
    Pendente --> Descartado: Excluído sem histórico
    Aprovado --> Transaction: Vira transação oficial
    EditadoEAprovado --> Transaction: Vira transação oficial
    Descartado --> [*]
```

> [!NOTE]
> **Decisão de Arquitetura**: Manter uma entidade dedicada `PendingTransaction` (onde `account` e `category` são nulos), sem poluir a entidade oficial `Transaction` que exige integridade relacional estrita.

---

## 5. Padrões Arquiteturais e Regras de Ouro

1. **Saldo Sempre Agregado**:
   - Nunca persista o saldo da conta na tabela `account`. Saldo é dinâmico: `initialBalance + Σ(receitas) - Σ(despesas)`.
2. **Respostas de Erro com RFC 7807**:
   - Todas as falhas de API devem retornar o formato padronizado `ErrorResponse` via `ExceptionHandler`.
3. **Sincronização Reativa com TanStack Query**:
   - Qualquer mutação de dados no frontend deve invalidar simultaneamente as chaves `['accounts']`, `['transactions']` e `['dashboard']`.
4. **Deep Linking na Busca**:
   - Todos os filtros de extrato devem refletir nos parâmetros de URL via `window.history.replaceState`.

---

## 6. Próximos Passos Recomendados

Para continuar a evolução do sistema de forma fluida e incremental:

1. 🎯 **Cartão de Crédito — Backend**:
   - Criar `CreditCardTransactionService` e `CreditCardTransactionController`.
   - Implementar a geração automática das parcelas futuras (`CreditCardInstallment`).
2. 🎯 **Cartão de Crédito — Frontend**:
   - Criar a página `/cards` com cards visuais dos cartões, resumo da fatura aberta e navegação mensal.
   - Criar modal de lançamento parcelado no cartão.
3. 🎯 **Categorias**:
   - Criar a migration `V3__seed_categories.sql` com categorias padrão do sistema.
   - Adicionar validação de tipo de categoria vs transação no backend.
4. 🎯 **Empréstimos / Contas a Receber**:
   - Criar entidades, migrations e tela dedicada para controle de devedores.
