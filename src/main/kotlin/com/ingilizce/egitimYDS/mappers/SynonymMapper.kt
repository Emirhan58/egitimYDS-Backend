package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymDto
import com.ingilizce.egitimYDS.domain.entities.Synonym


object SynonymMapper {
    fun toDto(e: Synonym) = SynonymDto(
        id = e.id,
        word = WordMapper.toDto(e.word),
        synonymWord= WordMapper.toDto(e.synonymWord),
        type = e.type,
        createdAt = e.createdAt.toString(),
        updatedAt = e.updatedAt.toString()
    )
}