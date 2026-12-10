package br.com.money.expenses.service

import br.com.money.expenses.model.dto.creditCardTransaction.CreditCardTransactionDto
import java.time.LocalDate


interface CreditCardTransactionService {
    fun createCreditCardTransaction(
        creditCardId: Long,
        amount: Double,
        description: String,
        establishment: String,
        categoryId: Long,
        numberOfInstallments: Int,
        transactionDate: LocalDate
    ): CreditCardTransactionDto

    fun getCreditCardTransactions(creditCardId: Long): List<CreditCardTransactionDto>
    fun deleteCreditCardTransaction(transactionId: Long)
}
