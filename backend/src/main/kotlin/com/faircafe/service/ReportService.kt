package com.faircafe.service

import com.faircafe.enums.OrderStatus
import com.faircafe.repository.OrderRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Service
class ReportService(
    private val orderRepository: OrderRepository
) {
    fun getDailySales(date: LocalDate = LocalDate.now()): DailySalesReport {
        val start = LocalDateTime.of(date, LocalTime.MIN)
        val end = LocalDateTime.of(date, LocalTime.MAX)
        val orders = orderRepository.findByCreatedAtBetween(start, end)
        val completedOrders = orders.filter { it.status == OrderStatus.COMPLETED }

        return DailySalesReport(
            date = date,
            totalOrders = orders.size,
            completedOrders = completedOrders.size,
            totalRevenue = completedOrders.sumOf { it.total.toDouble() }.let { BigDecimal.valueOf(it) },
            averageOrderValue = if (completedOrders.isNotEmpty())
                BigDecimal.valueOf(completedOrders.sumOf { it.total.toDouble() } / completedOrders.size)
            else BigDecimal.ZERO
        )
    }
}

data class DailySalesReport(
    val date: LocalDate,
    val totalOrders: Int,
    val completedOrders: Int,
    val totalRevenue: BigDecimal,
    val averageOrderValue: BigDecimal
)
