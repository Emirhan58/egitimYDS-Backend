package com.ingilizce.egitimYDS.domain.dtos.exam

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class ExamAppearanceCreateRequest(
    @field:NotNull
    var wordId: Long,
    @field:NotBlank @field:Size(max = 64)
    val examName: String,
    val examYear: Int? = null,
    @field:Size(max = 64)
    val examPart: String? = null,
    val reference: String? = null
)