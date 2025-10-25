package com.ingilizce.egitimYDS.domain.dtos.synonym

import com.ingilizce.egitimYDS.domain.enums.SynonymType
import jakarta.validation.constraints.NotNull

data class SynonymCreateRequest(
    @field:NotNull
    var wordId: Long,
    @field:NotNull
    var synonymWordId: Long,
    @field:NotNull
    var type: SynonymType
)