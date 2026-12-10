package br.com.money.expenses.service.impl

import br.com.money.expenses.exceptions.CreditCardNotFoundException
import br.com.money.expenses.exceptions.CreditCardTransactionNotFoundException
import br.com.money.expenses.model.dto.creditCardTransaction.CreditCardTransactionDto
import br.com.money.expenses.model.entity.CreditCardTransaction
import br.com.money.expenses.repository.CategoryRepository
import br.com.money.expenses.repository.CreditCardRepository
import br.com.money.expenses.repository.CreditCardTransactionRepository
import br.com.money.expenses.service.CreditCardInstallmentService
import br.com.money.expenses.service.CreditCardTransactionService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class CreditCardTransactionServiceImpl(
    private val creditCardTransactionRepository: CreditCardTransactionRepository,
    private val creditCardRepository: CreditCardRepository,
    private val creditCardInstallmentService: CreditCardInstallmentService,
    private val categoryRepository: CategoryRepository
) : CreditCardTransactionService {

    @Transactional
    override fun createCreditCardTransaction(
        creditCardId: Long,
        amount: Double,
        description: String,
        establishment: String,
        categoryId: Long,
        numberOfInstallments: Int,
        transactionDate: LocalDate
    ): CreditCardTransactionDto {
        if (numberOfInstallments < 1) {
            throw IllegalArgumentException("Number of installments must be greater than 0")
        }

        val creditCard = creditCardRepository.findById(creditCardId)
            .orElseThrow { CreditCardNotFoundException(creditCardId) };
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { IllegalArgumentException("Category not found") };

        val transaction = creditCardTransactionRepository.save(
            CreditCardTransaction(
                creditCardId = creditCard,
                totalAmount = amount,
                description = description,
                establishment = establishment,
                category = category,
                numberOfInstallments = numberOfInstallments,
                transactionDate = transactionDate,
                isActive = true
            )
        )

        creditCardInstallmentService.createCreditCardInstallments(transaction)

        return CreditCardTransactionDto.fromModel(transaction)
    }

    override fun getCreditCardTransactions(creditCardId: Long): List<CreditCardTransactionDto> {
        val transactions = creditCardTransactionRepository.findByCreditCardIdAndIsActiveTrue(creditCardId)
        return transactions.map { CreditCardTransactionDto.fromModel(it) }
    }

    override fun deleteCreditCardTransaction(transactionId: Long) {
        val transaction = creditCardTransactionRepository.findById(transactionId)
            .orElseThrow { CreditCardTransactionNotFoundException(transactionId) }

        creditCardInstallmentService.deleteCreditCardInstallments(transaction)

        transaction.isActive = false
        creditCardTransactionRepository.save(transaction)
    }
}
