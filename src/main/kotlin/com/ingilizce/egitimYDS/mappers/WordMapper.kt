package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.entities.Word


object WordMapper {
    fun toDto(entity: Word): WordDto =
        WordDto(
            id = entity.id,
            textEn = entity.textEn,
            partOfSpeech = entity.partOfSpeech,
            difficulty = entity.difficulty,
            createdAt = entity.createdAt?.toString(),
            updatedAt = entity.updatedAt?.toString()
        )

    fun toDtoList(list: List<Word>) = list.map(::toDto)
}