package com.faircafe.repository

import com.faircafe.entity.Order
import com.faircafe.enums.OrderStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface OrderRepository : JpaRepository<Order, Long> {
    fun findByStatusOrderByCreatedAtDesc(status: OrderStatus): List<Order>
    fun findByCreatedAtBetween(start: LocalDateTime, end: LocalDateTime): List<Order>
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Order>
    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Order>
    fun countByStatus(status: OrderStatus): Long
    fun findTopByOrderByOrderNumberDesc(): Order?
}
