package com.ingilizce.egitimYDS.domain.dtos.practice

data class PracticeAnswerResponse(
    val wordId: Long,
    val isCorrect: Boolean,
    val nextReviewAt: String,
    val intervalDays: Int,
    val easiness: Double,
    val repetitions: Int
)