package com.ingilizce.egitimYDS.domain.dtos.word

data class RowErrorDto(
    val index: Int,                 // JSON dizisindeki sıra (0-based)
    val message: String,
    val textEn: String? = null
)