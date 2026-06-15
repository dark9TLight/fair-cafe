package com.faircafe.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "customers")
data class Customer(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(length = 20)
    var phone: String? = null,

    @Column(length = 150)
    var email: String? = null,

    @Column(name = "loyalty_points", nullable = false)
    var loyaltyPoints: Int = 0,

    @Column(name = "total_spent", nullable = false, precision = 12, scale = 2)
    var totalSpent: BigDecimal = BigDecimal.ZERO,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)
