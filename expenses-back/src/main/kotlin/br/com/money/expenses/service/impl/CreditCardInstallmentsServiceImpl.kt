package br.com.money.expenses.service.impl

import br.com.money.expenses.helpers.CreditCardTransactionHelpers
import br.com.money.expenses.model.entity.CreditCardInstallment
import br.com.money.expenses.model.entity.CreditCardTransaction
import br.com.money.expenses.repository.CreditCardInstallmentRepository
import br.com.money.expenses.service.CreditCardInstallmentService
import org.springframework.stereotype.Service
import kotlin.math.roundToInt

@Service
class CreditCardInstallmentsServiceImpl(
    private val creditCardInstallmentRepository: CreditCardInstallmentRepository
) : CreditCardInstallmentService {

    override fun createCreditCardInstallments(
        creditCardTransaction: CreditCardTransaction
    ) {
        val numberOfInstallments = creditCardTransaction.numberOfInstallments
        require(numberOfInstallments >= 1) { "Number of installments must be at least 1" }

        val firstBillingMonth = CreditCardTransactionHelpers.calculateBillingMonth(
            purchaseDate = creditCardTransaction.transactionDate,
            billingClosingDay = creditCardTransaction.creditCardId.closingDay
        )

        val totalCents = (creditCardTransaction.totalAmount * 100).roundToInt()
        val baseCents = totalCents / numberOfInstallments
        val remainderCents = totalCents % numberOfInstallments

        val installments = (1..numberOfInstallments).map { n ->
            val billingMonth = firstBillingMonth.plusMonths((n - 1).toLong())
            val installmentCents = if (n == 1) baseCents + remainderCents else baseCents

            CreditCardInstallment(
                creditCardTransaction = creditCardTransaction,
                installmentNumber = n,
                amount = installmentCents / 100.0,
                billingYear = billingMonth.year,
                billingMonth = billingMonth.monthValue
            )
        }

        creditCardInstallmentRepository.saveAll(installments)
    }

    override fun deleteCreditCardInstallments(creditCardTransaction: CreditCardTransaction) {
        val installments = creditCardInstallmentRepository.findByCreditCardTransactionId(creditCardTransaction.id)

        installments.forEach { installment ->
            if (installment.status == 1) {
                creditCardInstallmentRepository.delete(installment)
            } else {
                throw IllegalStateException("Cannot delete paid installments")
            }
        }
    }
}
