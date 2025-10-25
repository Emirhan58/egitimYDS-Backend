package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExamAppearanceService {
    fun create(req: ExamAppearanceCreateRequest): ExamAppearance
    fun get(id: Long): ExamAppearance
    fun search(
        search: String,
        wordId: Long?,
        year: Int?,
        examName: String?,
        pos: String?,
        pageable: Pageable
    ): Page<ExamAppearance>
    fun update(id: Long, req: ExamAppearanceUpdateRequest): ExamAppearance
    fun delete(id: Long)
}