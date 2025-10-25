package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeLogDto
import com.ingilizce.egitimYDS.domain.entities.PracticeLog

object PracticeMapper {
    fun toLogDto(e: PracticeLog) = PracticeLogDto(
        wordTextEn = e.word.textEn,
        isCorrect = e.isCorrect,
        createdAt = e.createdAt.toString()
    )
}