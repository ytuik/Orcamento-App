package br.com.money.expenses.model.dto.createCardTransaction

import br.com.money.expenses.model.dto.creditCard.CreditCardInstallmentDto
import br.com.money.expenses.model.entity.CreditCardTransaction

data class CreditCardTransactionDto(
    val id: Long,
    val description: String,
    val establishment: String,
    val totalAmount: Double,
    val categoryId: Long?,
    val categoryName: String?,
    val transactionDate: String,
    val numberOfInstallments: Int,
    val installments: List<CreditCardInstallmentDto>
) {
    companion object {
        fun fromModel( transaction: CreditCardTransaction) : CreditCardTransactionDto {
            return CreditCardTransactionDto(
                id = transaction.id,
                description = transaction.description,
                establishment = transaction.establishment,
                totalAmount = transaction.totalAmount,
                categoryId = transaction.category?.id,
                categoryName = transaction.category?.name,
                transactionDate = transaction.transactionDate.toString(),
                numberOfInstallments = transaction.numberOfInstallments,
                installments = transaction.installments.map { CreditCardInstallmentDto.fromModel(it) }
            )
        }
    }
}