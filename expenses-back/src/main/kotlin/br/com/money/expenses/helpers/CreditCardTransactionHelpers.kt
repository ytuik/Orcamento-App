package br.com.money.expenses.helpers

import java.time.LocalDate
import java.time.YearMonth

object CreditCardTransactionHelpers {

    fun calculateBillingMonth(purchaseDate: LocalDate, billingClosingDay: Int): YearMonth {
        val closingDay = minOf(billingClosingDay, purchaseDate.month.length(purchaseDate.isLeapYear))
        return if (purchaseDate.dayOfMonth <= closingDay) {
            YearMonth.from(purchaseDate)
        } else {
            YearMonth.from(purchaseDate).plusMonths(1)
        }
    }

    fun calculateDueDate(billingYear: Int, billingMonth: Int, dueDay: Int, closingDay: Int): LocalDate {
        val billing = YearMonth.of(billingYear, billingMonth)
        val dueYearMonth = if (dueDay <= closingDay) billing.plusMonths(1) else billing
        return LocalDate.of(
            dueYearMonth.year,
            dueYearMonth.monthValue,
            minOf(dueDay, dueYearMonth.lengthOfMonth())
        )
    }
}
