package com.ingilizce.egitimYDS.domain.entities

import com.ingilizce.egitimYDS.domain.model.common.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "words")
class Word(

    @Column(name = "text_en", nullable = false, length = 128, unique = true)
    var textEn: String,

    @Column(name = "part_of_speech", length = 32)
    var partOfSpeech: String? = null,

    @Column(name = "difficulty")
    var difficulty: Int = 1

) : BaseEntity()