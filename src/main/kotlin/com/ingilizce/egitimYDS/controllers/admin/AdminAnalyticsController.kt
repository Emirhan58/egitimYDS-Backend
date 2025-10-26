package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto
import com.ingilizce.egitimYDS.domain.enums.PartOfSpeech
import com.ingilizce.egitimYDS.services.AdvancedAnalyticsService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/v1/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
@Tag(
    name = "Teacher/Admin Analytics",
    description = "Teacher/Admin Analytics for observing their students' stats"
)
class AdminAnalyticsController(
    private val analyticsService: AdvancedAnalyticsService
) {

    @GetMapping("/users/{userId}/advanced")
    fun advancedForUser(
        @PathVariable userId: Long,
        @RequestParam(required = false) days: Int?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate?,
        @RequestParam(required = false) pos: PartOfSpeech?,
        @RequestParam(required = false) leechMinWrong: Int?,
        @RequestParam(required = false) masterEf: Double?,
        @RequestParam(required = false) masterReps: Int?,
        @RequestParam(required = false) masterMinInterval: Int?
    ): ResponseEntity<AdvancedAnalyticsDto> {

        val dto = analyticsService.build(
            userId = userId,
            days = days,
            from = from,
            to = to,
            pos = pos?.name,
            leechMinWrong = leechMinWrong,
            masterEf = masterEf,
            masterReps = masterReps,
            masterMinInterval = masterMinInterval
        )
        return ResponseEntity.ok(dto)
    }
    @GetMapping("/users/{userId}/leeches")
    fun leechesForUser(
        @PathVariable userId: Long,
        @RequestParam(required = false) minWrong: Int?,
        @RequestParam(required = false) pos: PartOfSpeech?
    ): ResponseEntity<List<LeechDto>> {

        val list = analyticsService.leeches(
            userId = userId,
            minWrong = (minWrong ?: 5),
            posLower = pos?.name.toString().lowercase()
        )
        return ResponseEntity.ok(list)
    }
}
