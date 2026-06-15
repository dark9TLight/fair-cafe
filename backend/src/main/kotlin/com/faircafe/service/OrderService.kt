package com.faircafe.service

import com.faircafe.dto.*
import com.faircafe.entity.*
import com.faircafe.enums.OrderStatus
import com.faircafe.enums.OrderType
import com.faircafe.exception.BadRequestException
import com.faircafe.exception.ResourceNotFoundException
import com.faircafe.mapper.OrderMapper
import com.faircafe.repository.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val menuItemRepository: MenuItemRepository,
    private val modifierRepository: ModifierRepository,
    private val userRepository: UserRepository,
    private val customerRepository: CustomerRepository,
    private val inventoryService: InventoryService,
    private val orderMapper: OrderMapper
) {
    @Transactional
    fun createOrder(request: CreateOrderRequest, userId: Long): OrderResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found: $userId") }

        val customer = request.customerId?.let {
            customerRepository.findById(it).orElse(null)
        }

        val orderNumber = generateOrderNumber()
        val orderType = try {
            OrderType.valueOf(request.orderType.uppercase())
        } catch (_: IllegalArgumentException) {
            throw BadRequestException("Invalid order type: ${request.orderType}")
        }

        val order = Order(
            orderNumber = orderNumber,
            user = user,
            customer = customer,
            tableNumber = request.tableNumber,
            orderType = orderType,
            status = OrderStatus.PENDING
        )

        var subtotal = BigDecimal.ZERO
        val orderItems = mutableListOf<OrderItem>()

        for (itemReq in request.items) {
            val menuItem = menuItemRepository.findById(itemReq.menuItemId)
                .orElseThrow { ResourceNotFoundException("Menu item not found: ${itemReq.menuItemId}") }

            val modifiers = if (itemReq.modifierIds.isNotEmpty()) {
                modifierRepository.findAllById(itemReq.modifierIds.toList())
            } else emptyList()

            val modifierPrice = modifiers.sumOf { it.priceAdjustment.toDouble() }.let {
                BigDecimal.valueOf(it)
            }
            val unitPrice = menuItem.price + modifierPrice
            val totalPrice = unitPrice * BigDecimal.valueOf(itemReq.quantity.toLong())

            subtotal += totalPrice

            val orderItem = OrderItem(
                order = order,
                menuItem = menuItem,
                quantity = itemReq.quantity,
                unitPrice = unitPrice,
                totalPrice = totalPrice,
                notes = itemReq.notes
            )

            val modifierEntities = modifiers.map { modifier ->
                OrderItemModifier(
                    orderItem = orderItem,
                    modifier = modifier,
                    modifierName = modifier.name,
                    priceAdjustment = modifier.priceAdjustment
                )
            }
            orderItem.modifiers.addAll(modifierEntities)
            orderItems.add(orderItem)
        }

        order.items.addAll(orderItems)
        order.subtotal = subtotal
        order.tax = subtotal * BigDecimal("0.10")
        order.total = subtotal + order.tax

        val saved = orderRepository.save(order)
        return orderMapper.toResponse(saved)
    }

    fun getOrder(id: Long): OrderResponse {
        val order = orderRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Order not found: $id") }
        return orderMapper.toResponse(order)
    }

    fun getOrders(page: Int = 0, size: Int = 20): Page<OrderResponse> {
        return orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
            .map { orderMapper.toResponse(it) }
    }

    fun getOrdersByStatus(status: String): List<OrderResponse> {
        val orderStatus = try {
            OrderStatus.valueOf(status.uppercase())
        } catch (_: IllegalArgumentException) {
            throw BadRequestException("Invalid status: $status")
        }
        return orderRepository.findByStatusOrderByCreatedAtDesc(orderStatus)
            .map { orderMapper.toResponse(it) }
    }

    @Transactional
    fun updateOrderStatus(id: Long, request: UpdateOrderStatusRequest): OrderResponse {
        val order = orderRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Order not found: $id") }

        val newStatus = try {
            OrderStatus.valueOf(request.status.uppercase())
        } catch (_: IllegalArgumentException) {
            throw BadRequestException("Invalid status: ${request.status}")
        }

        val updated = order.copy(status = newStatus)
        val saved = orderRepository.save(updated)

        if (newStatus == OrderStatus.COMPLETED) {
            inventoryService.deductInventoryForOrder(saved)
        }

        return orderMapper.toResponse(saved)
    }

    fun getTodayOrders(): List<OrderResponse> {
        val start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN)
        val end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX)
        return orderRepository.findByCreatedAtBetween(start, end).map { orderMapper.toResponse(it) }
    }

    private fun generateOrderNumber(): String {
        val datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val lastOrder = orderRepository.findTopByOrderByOrderNumberDesc()
        val seq = if (lastOrder != null && lastOrder.orderNumber.startsWith(datePart)) {
            (lastOrder.orderNumber.substring(9).toInt() + 1)
        } else 1
        return "$datePart${"%04d".format(seq)}"
    }
}
