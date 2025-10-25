package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.dashboard.DailyTrendDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.DashboardOverviewDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.PosPerformanceDto

interface PracticeAnalyticsService {
    fun getOverview(userId: Long): DashboardOverviewDto
    fun getDailyTrend(userId: Long): List<DailyTrendDto>
    fun getPosPerformance(userId: Long): List<PosPerformanceDto>
}