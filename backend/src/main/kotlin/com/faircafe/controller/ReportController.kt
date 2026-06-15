package com.faircafe.controller

import com.faircafe.dto.ApiResponse
import com.faircafe.service.DailySalesReport
import com.faircafe.service.ReportService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
class ReportController(
    private val reportService: ReportService
) {
    @GetMapping("/daily-sales")
    fun getDailySales(@RequestParam(required = false) date: String?): ResponseEntity<ApiResponse<DailySalesReport>> {
        val reportDate = if (date != null) LocalDate.parse(date) else LocalDate.now()
        val report = reportService.getDailySales(reportDate)
        return ResponseEntity.ok(ApiResponse(success = true, data = report))
    }
}
