package com.ingilizce.egitimYDS.domain.dtos.dashboard

data class DashboardOverviewDto(
    val totalPracticed: Long,
    val totalCorrect: Long,
    val totalWrong: Long,
    val accuracy: Double,
    val avgEasiness: Double,
    val avgInterval: Double
)