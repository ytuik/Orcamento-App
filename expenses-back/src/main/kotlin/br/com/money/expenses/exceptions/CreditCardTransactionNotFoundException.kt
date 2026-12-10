package br.com.money.expenses.exceptions

class CreditCardTransactionNotFoundException(transactionId: Long) :
    RuntimeException("Transaction not found: $transactionId")
