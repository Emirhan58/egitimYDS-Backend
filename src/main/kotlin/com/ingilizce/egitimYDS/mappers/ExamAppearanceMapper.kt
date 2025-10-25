package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceDto
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance

object ExamAppearanceMapper {
    fun toDto(e: ExamAppearance) = ExamAppearanceDto(
        id = e.id!!,
        word = WordMapper.toDto(e.word),
        examName = e.examName,
        examYear = e.examYear,
        examPart = e.examPart,
        reference = e.reference,
        createdAt = e.createdAt.toString(),
        updatedAt = e.updatedAt.toString()
    )
}