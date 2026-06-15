package com.faircafe.repository

import com.faircafe.entity.RecipeItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface RecipeItemRepository : JpaRepository<RecipeItem, Long> {
    fun findByMenuItemId(menuItemId: Long): List<RecipeItem>
}
