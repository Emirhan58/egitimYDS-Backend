package com.ingilizce.egitimYDS.domain.dtos.meaning

import jakarta.validation.constraints.Size

data class MeaningUpdateRequest(
    val meaningTr: String? = null,
    @field:Size(max = 32)
    val register: String? = null,
    val note: String? = null
)