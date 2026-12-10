package br.com.money.expenses.service

import br.com.money.expenses.model.entity.CreditCardTransaction


interface CreditCardInstallmentService {
    fun createCreditCardInstallments(
        creditCardTransaction: CreditCardTransaction
    )

    fun deleteCreditCardInstallments(creditCardTransaction: CreditCardTransaction)
}
