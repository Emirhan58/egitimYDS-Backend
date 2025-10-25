package com.ingilizce.egitimYDS.domain.dtos.dashboard

data class DailyTrendDto(
    val date: String,
    val correct: Long,
    val wrong: Long,
    val accuracy: Double
)