package com.ingilizce.egitimYDS.domain.dtos.word

data class WordDto(
    val id: Long?,
    val textEn: String,
    val partOfSpeech: String?,
    val difficulty: Int,
    val createdAt: String?,
    val updatedAt: String?
)