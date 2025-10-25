package com.ingilizce.egitimYDS.domain.dtos.dashboard

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto

data class MasteredDto(
    val word: WordDto,
    val repetitions: Int,
    val easiness: Double,
    val intervalDays: Int
)