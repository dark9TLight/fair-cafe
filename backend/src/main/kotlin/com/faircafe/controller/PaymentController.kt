package com.faircafe.controller

import com.faircafe.dto.*
import com.faircafe.service.PaymentService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(
    private val paymentService: PaymentService
) {
    @PostMapping
    fun processPayment(@Valid @RequestBody request: ProcessPaymentRequest): ResponseEntity<ApiResponse<PaymentResponse>> {
        val payment = paymentService.processPayment(request)
        return ResponseEntity.ok(ApiResponse(success = true, data = payment))
    }

    @GetMapping("/order/{orderId}")
    fun getPaymentsByOrder(@PathVariable orderId: Long): ResponseEntity<ApiResponse<List<PaymentResponse>>> {
        val payments = paymentService.getPaymentsByOrder(orderId)
        return ResponseEntity.ok(ApiResponse(success = true, data = payments))
    }
}
