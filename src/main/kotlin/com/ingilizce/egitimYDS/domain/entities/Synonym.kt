package com.ingilizce.egitimYDS.domain.entities

import com.ingilizce.egitimYDS.domain.enums.SynonymType
import com.ingilizce.egitimYDS.domain.model.common.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "synonyms")
class Synonym(

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id", nullable = false)
    var word: Word,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "synonym_word_id", nullable = false)
    var synonymWord: Word,

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 8)
    var type: SynonymType

) : BaseEntity()