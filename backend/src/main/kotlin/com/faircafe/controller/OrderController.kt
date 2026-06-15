package com.faircafe.controller

import com.faircafe.config.UserPrincipal
import com.faircafe.dto.*
import com.faircafe.service.OrderService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(
    private val orderService: OrderService
) {
    @PostMapping
    fun createOrder(
        @Valid @RequestBody request: CreateOrderRequest,
        @AuthenticationPrincipal principal: UserPrincipal
    ): ResponseEntity<ApiResponse<OrderResponse>> {
        val order = orderService.createOrder(request, principal.userId)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(success = true, data = order))
    }

    @GetMapping("/{id}")
    fun getOrder(@PathVariable id: Long): ResponseEntity<ApiResponse<OrderResponse>> {
        val order = orderService.getOrder(id)
        return ResponseEntity.ok(ApiResponse(success = true, data = order))
    }

    @GetMapping
    fun getOrders(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(required = false) status: String?
    ): ResponseEntity<ApiResponse<Any>> {
        if (status != null) {
            val orders = orderService.getOrdersByStatus(status)
            return ResponseEntity.ok(ApiResponse(success = true, data = orders))
        }
        val orders = orderService.getOrders(page, size)
        return ResponseEntity.ok(ApiResponse(success = true, data = orders))
    }

    @PatchMapping("/{id}/status")
    fun updateStatus(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateOrderStatusRequest
    ): ResponseEntity<ApiResponse<OrderResponse>> {
        val order = orderService.updateOrderStatus(id, request)
        return ResponseEntity.ok(ApiResponse(success = true, data = order))
    }

    @GetMapping("/today")
    fun getTodayOrders(): ResponseEntity<ApiResponse<List<OrderResponse>>> {
        val orders = orderService.getTodayOrders()
        return ResponseEntity.ok(ApiResponse(success = true, data = orders))
    }
}
