package com.ingilizce.egitimYDS.domain.dtos.dashboard


// Heatmap: hafta günü (1=Mon..7=Sun), saat (0..23), adet
data class HeatCellDto(
    val dow: Int,
    val hour: Int,
    val count: Long
)