package com.ingilizce.egitimYDS.domain.dtos.synonym

import com.ingilizce.egitimYDS.domain.enums.SynonymType

data class SynonymUpdateRequest(
    val type: SynonymType? = null
)