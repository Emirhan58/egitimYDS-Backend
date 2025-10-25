package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.repositories.ExamAppearanceRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.ExamAppearanceService
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ExamAppearanceServiceImpl(
    private val repo: ExamAppearanceRepository,
    private val wordRepo: WordRepository
) : ExamAppearanceService {

    @Transactional
    override fun create(req: ExamAppearanceCreateRequest): ExamAppearance {
        val word: Word = wordRepo.findById(req.wordId)
            .orElseThrow { EntityNotFoundException("Word not found: ${req.wordId}") }

        val e = ExamAppearance(
            word = word,
            examName = req.examName.trim(),
            examYear = req.examYear,
            examPart = req.examPart?.trim(),
            reference = req.reference
        )
        return repo.save(e)
    }

    @Transactional(readOnly = true)
    override fun get(id: Long): ExamAppearance =
        repo.findById(id).orElseThrow { EntityNotFoundException("ExamAppearance not found: $id") }

    @Transactional(readOnly = true)
    override fun search(
        search: String,
        wordId: Long?,
        year: Int?,
        examName: String?,
        pos: String?,
        pageable: Pageable
    ): Page<ExamAppearance> {
        val q = search.trim().ifBlank { null }
        val pattern   = q?.lowercase()?.let { "%$it%" }
        val examLower = examName?.trim()?.lowercase()
        val posLower  = pos?.trim()?.lowercase()
        return repo.search(wordId, year, examLower, posLower, pattern, pageable)
    }

    @Transactional
    override fun update(id: Long, req: ExamAppearanceUpdateRequest): ExamAppearance {
        val e = get(id)
        req.examName?.let { e.examName = it.trim() }
        if (req.examYear != null) e.examYear = req.examYear
        req.examPart?.let { e.examPart = it.trim() }
        if (req.reference != null) e.reference = req.reference
        return repo.save(e)
    }

    @Transactional
    override fun delete(id: Long) {
        val e = get(id)
        repo.delete(e)
    }
}
