package com.ingilizce.egitimYDS.domain.entities


import com.ingilizce.egitimYDS.domain.model.common.BaseEntity
import jakarta.persistence.*

@Entity
@Table(name = "exam_appearances")
class ExamAppearance(

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id", nullable = false)
    var word: Word,

    @Column(name = "exam_name", nullable = false, length = 64)
    var examName: String,

    @Column(name = "exam_year")
    var examYear: Int? = null,

    @Column(name = "exam_part", length = 64)
    var examPart: String? = null,

    @Column(name = "reference", columnDefinition = "TEXT")
    var reference: String? = null

) : BaseEntity()