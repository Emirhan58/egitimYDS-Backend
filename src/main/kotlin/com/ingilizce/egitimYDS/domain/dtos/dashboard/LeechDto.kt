package com.ingilizce.egitimYDS.domain.dtos.dashboard

import com.ingilizce.egitimYDS.domain.dtos.word.WordDto

// Leech words: çok hata yapılan kelimeler
data class LeechDto(
    val word: WordDto,
    val wrongCount: Int,
    val correctCount: Int,
    val easiness: Double
)