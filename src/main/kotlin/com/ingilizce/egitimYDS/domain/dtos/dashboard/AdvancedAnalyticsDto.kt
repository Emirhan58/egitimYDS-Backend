package com.ingilizce.egitimYDS.domain.dtos.dashboard

// Hepsini tek payload’la dönen birleşik DTO
data class AdvancedAnalyticsDto(
    val retention7: RetentionDto,
    val retention14: RetentionDto,
    val retention30: RetentionDto,
    val streak: StreakDto,
    val leeches: List<LeechDto>,
    val mastered: List<MasteredDto>,
    val heatmap: List<HeatCellDto>,
    val responseTimes: ResponseTimeStatsDto,
    val dueBuckets: List<DueBucketDto>
)