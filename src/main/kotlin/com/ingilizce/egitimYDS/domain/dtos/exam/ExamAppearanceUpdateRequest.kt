package com.ingilizce.egitimYDS.domain.dtos.exam

import jakarta.validation.constraints.Size

data class ExamAppearanceUpdateRequest(
    @field:Size(max = 64)
    val examName: String? = null,
    val examYear: Int? = null,
    @field:Size(max = 64)
    val examPart: String? = null,
    val reference: String? = null
)