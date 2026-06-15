package com.faircafe.repository

import com.faircafe.entity.ModifierGroup
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ItemModifierGroupRepository : JpaRepository<ModifierGroup, Long> {

    @Query("SELECT mg FROM ModifierGroup mg JOIN mg.modifiers m WHERE m.id IN :modifierIds")
    fun findGroupsByModifierIds(modifierIds: List<Long>): List<ModifierGroup>

    fun findByMenuItemsId(menuItemId: Long): List<ModifierGroup>
}
