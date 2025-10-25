package com.ingilizce.egitimYDS.domain.dtos.dashboard

// Response time stats
data class ResponseTimeStatsDto(
    val count: Long,
    val avgMs: Double?,
    val p50Ms: Int?,
    val p90Ms: Int?
)