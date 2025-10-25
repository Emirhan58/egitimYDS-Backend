package com.ingilizce.egitimYDS.domain.entities

import com.ingilizce.egitimYDS.domain.model.common.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "user_word_stats")
class UserWordStat(
    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id")
    var word: Word,

    var correctCount: Int = 0,
    var wrongCount: Int = 0,
    var easiness: Double = 2.5,
    var intervalDays: Int = 1,
    var repetitions: Int = 0,

    var nextReviewAt: LocalDateTime? = null,
    var lastPracticed: LocalDateTime? = null
) : BaseEntity()