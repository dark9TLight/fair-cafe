package com.faircafe.service

import com.faircafe.dto.InventoryItemRequest
import com.faircafe.dto.InventoryItemResponse
import com.faircafe.entity.InventoryTransaction
import com.faircafe.entity.Order
import com.faircafe.enums.TransactionType
import com.faircafe.exception.ResourceNotFoundException
import com.faircafe.mapper.InventoryMapper
import com.faircafe.repository.InventoryItemRepository
import com.faircafe.repository.InventoryTransactionRepository
import com.faircafe.repository.RecipeItemRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class InventoryService(
    private val inventoryItemRepository: InventoryItemRepository,
    private val inventoryTransactionRepository: InventoryTransactionRepository,
    private val recipeItemRepository: RecipeItemRepository,
    private val inventoryMapper: InventoryMapper
) {
    fun getAllItems(): List<InventoryItemResponse> =
        inventoryItemRepository.findAll().map { inventoryMapper.toResponse(it) }

    fun getItem(id: Long): InventoryItemResponse {
        val item = inventoryItemRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Inventory item not found: $id") }
        return inventoryMapper.toResponse(item)
    }

    @Transactional
    fun createItem(request: InventoryItemRequest): InventoryItemResponse {
        val entity = inventoryMapper.toEntity(request)
        val saved = inventoryItemRepository.save(entity)
        return inventoryMapper.toResponse(saved)
    }

    @Transactional
    fun updateItem(id: Long, request: InventoryItemRequest): InventoryItemResponse {
        val item = inventoryItemRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Inventory item not found: $id") }
        val updated = item.copy(name = request.name, unit = request.unit,
            stockQuantity = request.stockQuantity, lowStockThreshold = request.lowStockThreshold)
        val saved = inventoryItemRepository.save(updated)
        return inventoryMapper.toResponse(saved)
    }

    @Transactional
    fun addStock(itemId: Long, quantity: BigDecimal, notes: String? = null) {
        val item = inventoryItemRepository.findById(itemId)
            .orElseThrow { ResourceNotFoundException("Inventory item not found: $itemId") }
        val updated = item.copy(stockQuantity = item.stockQuantity + quantity)
        inventoryItemRepository.save(updated)

        inventoryTransactionRepository.save(
            InventoryTransaction(
                inventoryItem = item,
                quantityChange = quantity,
                transactionType = TransactionType.IN,
                notes = notes
            )
        )
    }

    fun getLowStockItems(): List<InventoryItemResponse> {
        return inventoryItemRepository.findByStockQuantityLessThanEqual(BigDecimal.ZERO)
            .map { inventoryMapper.toResponse(it) }
            .filter { it.isLowStock }
    }

    @Transactional
    fun deductInventoryForOrder(order: Order) {
        for (orderItem in order.items) {
            val recipes = recipeItemRepository.findByMenuItemId(orderItem.menuItem.id!!)
            for (recipe in recipes) {
                val totalRequired = recipe.quantityRequired * BigDecimal.valueOf(orderItem.quantity.toLong())
                val inventory = recipe.inventoryItem
                val newStock = inventory.stockQuantity - totalRequired
                val updated = inventory.copy(stockQuantity = newStock)
                inventoryItemRepository.save(updated)

                inventoryTransactionRepository.save(
                    InventoryTransaction(
                        inventoryItem = inventory,
                        quantityChange = totalRequired.negate(),
                        transactionType = TransactionType.OUT,
                        referenceType = "ORDER",
                        referenceId = order.id,
                        notes = "Order #${order.orderNumber}: ${orderItem.menuItem.name} x${orderItem.quantity}"
                    )
                )
            }
        }
    }
}
