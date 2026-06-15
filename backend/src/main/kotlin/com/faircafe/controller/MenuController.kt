package com.faircafe.controller

import com.faircafe.dto.*
import com.faircafe.service.MenuService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/menu")
class MenuController(
    private val menuService: MenuService
) {
    @GetMapping("/categories")
    fun getCategories(): ResponseEntity<ApiResponse<List<CategoryResponse>>> {
        val categories = menuService.getActiveCategories()
        return ResponseEntity.ok(ApiResponse(success = true, data = categories))
    }

    @GetMapping("/categories/all")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun getAllCategories(): ResponseEntity<ApiResponse<List<CategoryResponse>>> {
        val categories = menuService.getAllCategories()
        return ResponseEntity.ok(ApiResponse(success = true, data = categories))
    }

    @GetMapping("/categories/{id}")
    fun getCategory(@PathVariable id: Long): ResponseEntity<ApiResponse<CategoryResponse>> {
        val category = menuService.getCategory(id)
        return ResponseEntity.ok(ApiResponse(success = true, data = category))
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun createCategory(@Valid @RequestBody request: CategoryRequest): ResponseEntity<ApiResponse<CategoryResponse>> {
        val category = menuService.createCategory(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(success = true, data = category))
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun updateCategory(@PathVariable id: Long, @Valid @RequestBody request: CategoryRequest): ResponseEntity<ApiResponse<CategoryResponse>> {
        val category = menuService.updateCategory(id, request)
        return ResponseEntity.ok(ApiResponse(success = true, data = category))
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun deleteCategory(@PathVariable id: Long): ResponseEntity<ApiResponse<Nothing>> {
        menuService.deleteCategory(id)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Category deleted"))
    }

    @GetMapping("/items")
    fun getMenuItems(@RequestParam(required = false) categoryId: Long?): ResponseEntity<ApiResponse<List<MenuItemResponse>>> {
        val items = if (categoryId != null) menuService.getMenuItemsByCategory(categoryId)
        else menuService.getAvailableMenuItems()
        return ResponseEntity.ok(ApiResponse(success = true, data = items))
    }

    @GetMapping("/items/{id}")
    fun getMenuItem(@PathVariable id: Long): ResponseEntity<ApiResponse<MenuItemResponse>> {
        val item = menuService.getMenuItem(id)
        return ResponseEntity.ok(ApiResponse(success = true, data = item))
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun createMenuItem(@Valid @RequestBody request: MenuItemRequest): ResponseEntity<ApiResponse<MenuItemResponse>> {
        val item = menuService.createMenuItem(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(success = true, data = item))
    }

    @PutMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun updateMenuItem(@PathVariable id: Long, @Valid @RequestBody request: MenuItemRequest): ResponseEntity<ApiResponse<MenuItemResponse>> {
        val item = menuService.updateMenuItem(id, request)
        return ResponseEntity.ok(ApiResponse(success = true, data = item))
    }

    @DeleteMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    fun deleteMenuItem(@PathVariable id: Long): ResponseEntity<ApiResponse<Nothing>> {
        menuService.deleteMenuItem(id)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Menu item deleted"))
    }
}
