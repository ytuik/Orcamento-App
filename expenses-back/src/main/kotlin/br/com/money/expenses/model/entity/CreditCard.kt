package br.com.money.expenses.model.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "credit_card")
data class CreditCard(
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String,
    val color: String,
    val iconKey: String,
    @Column(name = "credit_limit", nullable = false)
    val limit: Double,
    @Column(name = "closing_day", nullable = false)
    val closingDay: Int,
    @Column(name = "due_date", nullable = false)
    val dueDate: Int,
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean,
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now(),
    @OneToMany(mappedBy = "creditCardId", cascade = [CascadeType.ALL])
    val transactions: List<CreditCardTransaction> = emptyList(),
)
