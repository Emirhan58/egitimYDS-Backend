package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto

interface AdvancedAnalyticsService {
    fun build(userId: Long): AdvancedAnalyticsDto
    fun leeches(userId: Long, minWrong: Int): List<LeechDto>
}