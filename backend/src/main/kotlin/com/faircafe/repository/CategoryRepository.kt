package com.faircafe.repository

import com.faircafe.entity.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    fun findAllByIsActiveTrueOrderByDisplayOrder(): List<Category>
}
