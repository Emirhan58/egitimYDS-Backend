package com.ingilizce.egitimYDS.domain.dtos.json

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class MeaningTrImportItem(
    val meaningTr: String,
    val register: String? = null,
    val note: String? = null
)