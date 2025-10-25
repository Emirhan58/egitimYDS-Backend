package com.ingilizce.egitimYDS.domain.dtos.meaning

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto

data class MeaningDto(
    val id: Long?,
    val word: WordDto,
    val meaningTr: String,
    val register: String?,
    val note: String?,
    val createdAt: String?,
    val updatedAt: String?
)