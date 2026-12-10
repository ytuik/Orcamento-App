INSERT INTO category (name, icon_key, color, type, is_system, is_active, budget_limit)
SELECT v.name, v.icon_key, v.color, v.type, TRUE, TRUE, NULL
FROM (VALUES
    -- Despesas (type = 2)
    ('Alimentação',             'FOOD',       'red',    2),
    ('Moradia',                 'HOME',       'purple', 2),
    ('Contas & Utilidades',     'UTILITIES',  'yellow', 2),
    ('Transporte',              'TRANSPORT',  'blue',   2),
    ('Saúde',                   'HEART',      'pink',   2),
    ('Educação',                'EDUCATION',  'blue',   2),
    ('Lazer',                   'COFFEE',     'orange', 2),
    ('Compras',                 'SHOPPING',   'purple', 2),
    ('Viagens',                 'PLANE',      'blue',   2),
    ('Assinaturas & Serviços',  'SMARTPHONE', 'gray',   2),
    ('Pagamento de Fatura',     'OTHER',      'dark',   2),
    ('Empréstimos',             'OTHER',      'orange', 2),
    ('Outros - Despesas',       'OTHER',      'gray',   2),

    -- Receitas (type = 1)
    ('Salário',                 'SALARY',     'green',  1),
    ('Investimentos',           'INVESTMENT', 'purple', 1),
    ('Empréstimos / Recebíveis','OTHER',      'green',  1),
    ('Outros - Receitas',       'OTHER',      'gray',   1)
) AS v(name, icon_key, color, type)
WHERE NOT EXISTS (
    SELECT 1
    FROM category c
    WHERE LOWER(c.name) = LOWER(v.name)
      AND c.type = v.type
);
