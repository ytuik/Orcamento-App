package br.com.money.expenses.model.dto.creditCard

import br.com.money.expenses.model.entity.CreditCardInstallment
import java.time.LocalDate

data class CreditCardInstallmentDto (
    val id : Long,
    val installmentNumber : Int,
    val amount : Double,
    val billingYear: Int,
    val billingMonth : Int,
    val status : Int,
    val paidAt: LocalDate? = null,
) {
    companion object {
        fun fromModel (creditCardInstallment: CreditCardInstallment) : CreditCardInstallmentDto {
            return CreditCardInstallmentDto(
                id = creditCardInstallment.id,
                installmentNumber = creditCardInstallment.installmentNumber,
                amount = creditCardInstallment.amount,
                billingYear = creditCardInstallment.billingYear,
                billingMonth = creditCardInstallment.billingMonth,
                status = creditCardInstallment.status,
                paidAt = creditCardInstallment.paidAt,
            )
        }
    }
}