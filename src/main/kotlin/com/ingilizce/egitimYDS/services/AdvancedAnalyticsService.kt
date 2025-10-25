package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto
import java.time.LocalDate

interface AdvancedAnalyticsService {
    fun build(
        userId: Long,
        days: Int?,
        from: LocalDate?,
        to: LocalDate?,
        pos: String?,
        leechMinWrong: Int?,
        masterEf: Double?,
        masterReps: Int?,
        masterMinInterval: Int?
    ): AdvancedAnalyticsDto
    fun leeches(userId: Long, minWrong: Int, posLower: String?): List<LeechDto>
}