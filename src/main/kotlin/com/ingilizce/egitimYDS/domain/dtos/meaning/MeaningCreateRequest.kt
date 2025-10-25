package com.ingilizce.egitimYDS.domain.dtos.meaning

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class MeaningCreateRequest(
    @field:NotNull
    var wordId: Long,
    @field:NotBlank
    val meaningTr: String,
    @field:Size(max = 32)
    val register: String? = null,
    val note: String? = null
)