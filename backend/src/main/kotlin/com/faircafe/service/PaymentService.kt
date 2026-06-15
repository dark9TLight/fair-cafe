package com.faircafe.service

import com.faircafe.dto.*
import com.faircafe.entity.Payment
import com.faircafe.enums.OrderStatus
import com.faircafe.enums.PaymentMethod
import com.faircafe.exception.BadRequestException
import com.faircafe.exception.ResourceNotFoundException
import com.faircafe.mapper.PaymentMapper
import com.faircafe.repository.OrderRepository
import com.faircafe.repository.PaymentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val orderRepository: OrderRepository,
    private val paymentMapper: PaymentMapper
) {
    @Transactional
    fun processPayment(request: ProcessPaymentRequest): PaymentResponse {
        val order = orderRepository.findById(request.orderId)
            .orElseThrow { ResourceNotFoundException("Order not found: ${request.orderId}") }

        if (order.status == OrderStatus.CANCELLED) {
            throw BadRequestException("Cannot pay for cancelled order")
        }

        if (order.status == OrderStatus.COMPLETED) {
            throw BadRequestException("Order is already completed")
        }

        val paymentMethod = try {
            PaymentMethod.valueOf(request.paymentMethod.uppercase())
        } catch (_: IllegalArgumentException) {
            throw BadRequestException("Invalid payment method: ${request.paymentMethod}")
        }

        if (request.amount < order.total) {
            throw BadRequestException("Insufficient payment amount")
        }

        val payment = Payment(
            order = order,
            amount = request.amount,
            paymentMethod = paymentMethod,
            referenceNumber = request.referenceNumber
        )

        val saved = paymentRepository.save(payment)

        val change = request.amount - order.total
        val updatedOrder = order.copy(
            status = OrderStatus.COMPLETED,
            payments = (order.payments + saved).toMutableList()
        )
        orderRepository.save(updatedOrder)

        return paymentMapper.toResponse(saved)
    }

    fun getPaymentsByOrder(orderId: Long): List<PaymentResponse> {
        return paymentRepository.findByOrderId(orderId).map { paymentMapper.toResponse(it) }
    }
}
