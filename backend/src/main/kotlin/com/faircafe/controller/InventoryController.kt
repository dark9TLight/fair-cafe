package com.faircafe.controller

import com.faircafe.dto.*
import com.faircafe.service.InventoryService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/v1/inventory")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
class InventoryController(
    private val inventoryService: InventoryService
) {
    @GetMapping
    fun getAllItems(): ResponseEntity<ApiResponse<List<InventoryItemResponse>>> {
        val items = inventoryService.getAllItems()
        return ResponseEntity.ok(ApiResponse(success = true, data = items))
    }

    @GetMapping("/{id}")
    fun getItem(@PathVariable id: Long): ResponseEntity<ApiResponse<InventoryItemResponse>> {
        val item = inventoryService.getItem(id)
        return ResponseEntity.ok(ApiResponse(success = true, data = item))
    }

    @PostMapping
    fun createItem(@Valid @RequestBody request: InventoryItemRequest): ResponseEntity<ApiResponse<InventoryItemResponse>> {
        val item = inventoryService.createItem(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(success = true, data = item))
    }

    @PutMapping("/{id}")
    fun updateItem(@PathVariable id: Long, @Valid @RequestBody request: InventoryItemRequest): ResponseEntity<ApiResponse<InventoryItemResponse>> {
        val item = inventoryService.updateItem(id, request)
        return ResponseEntity.ok(ApiResponse(success = true, data = item))
    }

    @PostMapping("/{id}/stock")
    fun addStock(@PathVariable id: Long, @RequestParam quantity: BigDecimal, @RequestParam(required = false) notes: String?): ResponseEntity<ApiResponse<Nothing>> {
        inventoryService.addStock(id, quantity, notes)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Stock updated"))
    }

    @GetMapping("/low-stock")
    fun getLowStock(): ResponseEntity<ApiResponse<List<InventoryItemResponse>>> {
        val items = inventoryService.getLowStockItems()
        return ResponseEntity.ok(ApiResponse(success = true, data = items))
    }
}
