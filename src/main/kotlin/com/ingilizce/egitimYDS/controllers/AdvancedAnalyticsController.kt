package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto
import com.ingilizce.egitimYDS.domain.enums.PartOfSpeech
import com.ingilizce.egitimYDS.services.AdvancedAnalyticsService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/v1/analytics/advanced")
@Tag(name = "Advanced Analytics", description = "Retention, Streak, Leech, Mastered, Heatmap")
class AdvancedAnalyticsController(
    private val service: AdvancedAnalyticsService
) {
    @GetMapping
    fun dashboard(
        @RequestAttribute("userId") userId: Long = 0,
        @RequestParam(required = false) days: Int?,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @RequestParam(required = false, defaultValue = "2025-10-01") from: LocalDate?,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @RequestParam(required = false, defaultValue = "2025-10-10") to: LocalDate?,
        @RequestParam(required = false) pos: PartOfSpeech?,
        @RequestParam(required = false) leechMinWrong: Int?,
        @RequestParam(required = false) masterEf: Double?,
        @RequestParam(required = false) masterReps: Int?,
        @RequestParam(required = false) masterMinInterval: Int?
    ): ResponseEntity<AdvancedAnalyticsDto> {
        val dto: AdvancedAnalyticsDto = service.build(userId, days, from, to, pos?.name, leechMinWrong, masterEf, masterReps, masterMinInterval)
        return ResponseEntity.ok(dto)
    }

    @GetMapping("/leeches")
    fun leeches(
        @RequestAttribute("userId") userId: Long = 0,
        @RequestParam(required = false) minWrong: Int?,
        @RequestParam(required = false) pos: PartOfSpeech?
    ): ResponseEntity<List<LeechDto>> {
        val list: List<LeechDto> = service.leeches(userId, minWrong ?: 5, pos?.name.toString().lowercase())
        return ResponseEntity.ok(list)
    }
}