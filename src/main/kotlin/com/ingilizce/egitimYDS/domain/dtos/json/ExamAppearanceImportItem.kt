package com.ingilizce.egitimYDS.domain.dtos.json

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class ExamAppearanceImportItem(
    val examName: String,
    val examYear: Int? = null,
    val examPart: String? = null,
    val reference: String? = null
)