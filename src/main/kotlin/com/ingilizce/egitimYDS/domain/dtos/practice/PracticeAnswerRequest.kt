package com.ingilizce.egitimYDS.domain.dtos.practice

data class PracticeAnswerRequest(
    val wordId: Long,
    val isCorrect: Boolean,
    val responseMs: Int? = null
)