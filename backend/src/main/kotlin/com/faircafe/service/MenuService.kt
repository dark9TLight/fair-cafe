package com.faircafe.service

import com.faircafe.dto.*
import com.faircafe.entity.Category
import com.faircafe.entity.MenuItem
import com.faircafe.exception.ResourceNotFoundException
import com.faircafe.mapper.MenuItemMapper
import com.faircafe.mapper.ModifierMapper
import com.faircafe.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MenuService(
    private val categoryRepository: CategoryRepository,
    private val menuItemRepository: MenuItemRepository,
    private val modifierGroupRepository: ModifierGroupRepository,
    private val itemModifierGroupRepository: ItemModifierGroupRepository,
    private val menuItemMapper: MenuItemMapper,
    private val modifierMapper: ModifierMapper
) {
    fun getActiveCategories(): List<CategoryResponse> =
        categoryRepository.findAllByIsActiveTrueOrderByDisplayOrder()
            .map { CategoryResponse(it.id!!, it.name, it.description, it.displayOrder, it.isActive) }

    fun getAllCategories(): List<CategoryResponse> =
        categoryRepository.findAll()
            .map { CategoryResponse(it.id!!, it.name, it.description, it.displayOrder, it.isActive) }

    fun getCategory(id: Long): CategoryResponse {
        val category = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found: $id") }
        return CategoryResponse(category.id!!, category.name, category.description, category.displayOrder, category.isActive)
    }

    @Transactional
    fun createCategory(request: CategoryRequest): CategoryResponse {
        val category = Category(name = request.name, description = request.description,
            displayOrder = request.displayOrder, isActive = request.isActive)
        val saved = categoryRepository.save(category)
        return CategoryResponse(saved.id!!, saved.name, saved.description, saved.displayOrder, saved.isActive)
    }

    @Transactional
    fun updateCategory(id: Long, request: CategoryRequest): CategoryResponse {
        val category = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found: $id") }
        val updated = category.copy(name = request.name, description = request.description,
            displayOrder = request.displayOrder, isActive = request.isActive)
        val saved = categoryRepository.save(updated)
        return CategoryResponse(saved.id!!, saved.name, saved.description, saved.displayOrder, saved.isActive)
    }

    @Transactional
    fun deleteCategory(id: Long) {
        val category = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found: $id") }
        categoryRepository.save(category.copy(isActive = false))
    }

    fun getAvailableMenuItems(): List<MenuItemResponse> {
        val items = menuItemRepository.findAllByIsAvailableTrue()
        return items.map { toMenuItemResponse(it) }
    }

    fun getMenuItemsByCategory(categoryId: Long): List<MenuItemResponse> {
        val items = menuItemRepository.findByCategoryIdAndIsAvailableTrue(categoryId)
        return items.map { toMenuItemResponse(it) }
    }

    fun getMenuItem(id: Long): MenuItemResponse {
        val item = menuItemRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Menu item not found: $id") }
        return toMenuItemResponse(item)
    }

    @Transactional
    fun createMenuItem(request: MenuItemRequest): MenuItemResponse {
        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow { ResourceNotFoundException("Category not found: ${request.categoryId}") }
        val item = MenuItem(category = category, name = request.name, description = request.description,
            price = request.price, imageUrl = request.imageUrl, isAvailable = request.isAvailable)
        val saved = menuItemRepository.save(item)
        return toMenuItemResponse(saved)
    }

    @Transactional
    fun updateMenuItem(id: Long, request: MenuItemRequest): MenuItemResponse {
        val item = menuItemRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Menu item not found: $id") }
        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow { ResourceNotFoundException("Category not found: ${request.categoryId}") }
        val updated = item.copy(category = category, name = request.name, description = request.description,
            price = request.price, imageUrl = request.imageUrl, isAvailable = request.isAvailable)
        val saved = menuItemRepository.save(updated)
        return toMenuItemResponse(saved)
    }

    @Transactional
    fun deleteMenuItem(id: Long) {
        val item = menuItemRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Menu item not found: $id") }
        menuItemRepository.save(item.copy(isAvailable = false))
    }

    private fun toMenuItemResponse(item: MenuItem): MenuItemResponse {
        val groups = itemModifierGroupRepository.findByMenuItemsId(item.id!!)
        val groupResponses = groups.map { modifierMapper.toGroupResponse(it) }
        return menuItemMapper.toResponse(item, groupResponses)
    }
}
