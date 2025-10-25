package com.ingilizce.egitimYDS.domain.dtos.dashboard

// Upcoming due dağılımı
data class DueBucketDto(
    val bucket: String, // "today","1d","3d","7d","14d+"
    val count: Long
)