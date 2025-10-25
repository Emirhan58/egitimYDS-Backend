package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.dashboard.DailyTrendDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.DashboardOverviewDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.PosPerformanceDto
import com.ingilizce.egitimYDS.services.PracticeAnalyticsService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/v1/analytics")
@Tag(name = "Practice Analytics", description = "User Dashboard & Performance")
class PracticeAnalyticsController(
    private val service: PracticeAnalyticsService
) {

    @GetMapping("/overview")
    fun overview(
        @RequestAttribute("userId") userId: Long = 0
    ): ResponseEntity<DashboardOverviewDto> {
        val overView: DashboardOverviewDto = service.getOverview(userId)
        return ResponseEntity.ok(overView)
    }

    @GetMapping("/trend")
    fun trend(
        @RequestAttribute("userId") userId: Long = 0
    ): ResponseEntity<List<DailyTrendDto>> {
        val trends: List<DailyTrendDto> = service.getDailyTrend(userId)
        return ResponseEntity.ok(trends)
    }

    @GetMapping("/pos")
    fun pos(
        @RequestAttribute("userId") userId: Long = 0
    ): ResponseEntity<List<PosPerformanceDto>> {
        val posPerformance: List<PosPerformanceDto> = service.getPosPerformance(userId)
        return ResponseEntity.ok(posPerformance)
    }
}