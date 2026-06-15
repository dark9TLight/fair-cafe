package com.faircafe.entity

import com.faircafe.enums.TransactionType
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "inventory_transactions")
data class InventoryTransaction(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    var inventoryItem: InventoryItem,

    @Column(name = "quantity_change", nullable = false, precision = 12, scale = 3)
    var quantityChange: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    var transactionType: TransactionType,

    @Column(name = "reference_type", length = 50)
    var referenceType: String? = null,

    @Column(name = "reference_id")
    var referenceId: Long? = null,

    @Column(columnDefinition = "TEXT")
    var notes: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)
