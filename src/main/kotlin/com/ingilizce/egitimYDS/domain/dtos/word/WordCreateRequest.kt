package com.ingilizce.egitimYDS.domain.dtos.word

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class WordCreateRequest(
    @field:NotBlank @field:Size(max = 128)
    val textEn: String,

    @field:Size(max = 32)
    val partOfSpeech: String? = null,

    @field:Min(1) @field:Max(10)
    val difficulty: Int = 1
)