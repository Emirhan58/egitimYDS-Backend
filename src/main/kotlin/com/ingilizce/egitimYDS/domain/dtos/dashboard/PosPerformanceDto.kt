package com.ingilizce.egitimYDS.domain.dtos.dashboard

data class PosPerformanceDto(
    val pos: String,
    val total: Long,
    val correct: Long,
    val accuracy: Double
)