package com.faircafe.entity

import com.faircafe.enums.SelectionType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "modifier_groups")
data class ModifierGroup(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 100)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "selection_type", nullable = false)
    var selectionType: SelectionType = SelectionType.SINGLE,

    @Column(name = "is_required", nullable = false)
    var isRequired: Boolean = false,

    @Column(name = "display_order", nullable = false)
    var displayOrder: Int = 0,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @OneToMany(mappedBy = "modifierGroup", cascade = [CascadeType.ALL], orphanRemoval = true)
    var modifiers: MutableList<Modifier> = mutableListOf()
)
