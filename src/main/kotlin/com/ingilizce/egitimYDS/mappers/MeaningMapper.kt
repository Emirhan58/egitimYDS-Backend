package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningDto
import com.ingilizce.egitimYDS.domain.entities.MeaningTr

object MeaningMapper {
    fun toDto(e: MeaningTr) = MeaningDto(
        id = e.id,
        word = WordMapper.toDto(e.word),
        meaningTr = e.meaningTr,
        register = e.register,
        note = e.note,
        createdAt = e.createdAt.toString(),
        updatedAt = e.updatedAt.toString()
    )
}