package com.faircafe.repository

import com.faircafe.entity.MenuItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MenuItemRepository : JpaRepository<MenuItem, Long> {
    fun findByCategoryIdAndIsAvailableTrue(categoryId: Long): List<MenuItem>
    fun findAllByIsAvailableTrue(): List<MenuItem>
    fun findByCategoryId(categoryId: Long): List<MenuItem>
}
