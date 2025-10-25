package com.ingilizce.egitimYDS.domain.entities

import com.ingilizce.egitimYDS.domain.model.common.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "practice_logs")
class PracticeLog(
    @Column(nullable = false)
    var userId: Long,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id")
    var word: Word,

    @Column(nullable = false)
    var isCorrect: Boolean,

    var responseMs: Int? = null,
    var score: Double? = null
) : BaseEntity()