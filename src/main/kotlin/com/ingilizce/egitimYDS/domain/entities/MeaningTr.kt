package com.ingilizce.egitimYDS.domain.entities


import jakarta.persistence.*
import com.ingilizce.egitimYDS.domain.model.common.BaseEntity

@Entity
@Table(name = "meanings_tr")
class MeaningTr(

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id", nullable = false)
    var word: Word,

    @Column(name = "meaning_tr", nullable = false, columnDefinition = "TEXT")
    var meaningTr: String,

    @Column(name = "register", length = 32)
    var register: String? = null,

    @Column(name = "note", columnDefinition = "TEXT")
    var note: String? = null

) : BaseEntity()