package com.ingilizce.egitimYDS.domain.dtos.dashboard

// Retention: dönemde pratik yapan kullanıcı için gün bazlı coverage
data class RetentionDto(
    val windowDays: Int,
    val activeDays: Int,
    val totalDays: Int,
    val retentionRate: Double // activeDays / totalDays
)
