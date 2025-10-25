package com.ingilizce.egitimYDS.domain.dtos.synonym

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.enums.SynonymType

data class SynonymDto(
    val id: Long?,
    val word: WordDto,
    val synonymWord: WordDto,
    val type: SynonymType,
    val createdAt: String?,
    val updatedAt: String?
)