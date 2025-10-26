package com.ingilizce.egitimYDS.domain.dtos.json

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class WordImportItem(
    val textEn: String,
    val partOfSpeech: String? = null,
    val difficulty: Int? = 1,

    // strings VEYA object list (karışık olabilir):
    val meaningsTr: List<Any>? = null,

    val exams: List<ExamAppearanceImportItem>? = null
)