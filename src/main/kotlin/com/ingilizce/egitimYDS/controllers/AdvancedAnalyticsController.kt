package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto
import com.ingilizce.egitimYDS.services.AdvancedAnalyticsService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/v1/analytics/advanced")
@Tag(name = "Advanced Analytics", description = "Retention, Streak, Leech, Mastered, Heatmap")
class AdvancedAnalyticsController(
    private val service: AdvancedAnalyticsService
) {
    @GetMapping
    fun dashboard(
        @RequestAttribute("userId") userId: Long = 0
    ): ResponseEntity<AdvancedAnalyticsDto> {
        val advancedAnalytics: AdvancedAnalyticsDto = service.build(userId)
        return ResponseEntity.ok(advancedAnalytics)
    }

    @GetMapping("/leeches")
    fun leeches(
        @RequestAttribute("userId") userId: Long = 0,
        @RequestParam(defaultValue = "5") minWrong: Int
    ): ResponseEntity<List<LeechDto>> {
        val leeches: List<LeechDto> = service.leeches(userId, minWrong)
        return ResponseEntity.ok(leeches)
    }
}