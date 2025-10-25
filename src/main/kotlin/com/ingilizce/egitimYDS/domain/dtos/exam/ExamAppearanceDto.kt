package com.ingilizce.egitimYDS.domain.dtos.exam

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto

data class ExamAppearanceDto(
    val id: Long,
    val word: WordDto,
    val examName: String,
    val examYear: Int?,
    val examPart: String?,
    val reference: String?,
    val createdAt: String?,
    val updatedAt: String?
)