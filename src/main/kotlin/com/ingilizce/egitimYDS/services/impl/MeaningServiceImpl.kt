package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.repositories.MeaningRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.MeaningService
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MeaningServiceImpl(
    private val meaningRepository: MeaningRepository,
    private val wordRepository: WordRepository
) : MeaningService {

    @Transactional
    override fun create(req: MeaningCreateRequest): MeaningTr {
        val word: Word = wordRepository.findById(req.wordId)
            .orElseThrow { EntityNotFoundException("Word not found: ${req.wordId}") }
        val entity = MeaningTr(
            word = word,
            meaningTr = req.meaningTr.trim(),
            register = req.register?.trim(),
            note = req.note
        )
        return meaningRepository.save(entity)
    }

    @Transactional(readOnly = true)
    override fun get(id: Long): MeaningTr =
        meaningRepository.findById(id).orElseThrow {
            EntityNotFoundException("Meaning not found with id: $id")
        }

    @Transactional(readOnly = true)
    override fun search(search: String, pos: String?, pageable: Pageable): Page<MeaningTr> {
        val q = search.trim().ifBlank { null }
        val pattern = q?.lowercase()?.let { "%$it%" }
        val posLower = pos?.trim()?.lowercase()
        return meaningRepository.search(pattern, posLower, pageable)
    }

    @Transactional
    override fun update(id: Long, req: MeaningUpdateRequest): MeaningTr {
        val entity = get(id)
        req.meaningTr?.let { entity.meaningTr = it.trim() }
        req.register?.let { entity.register = it.trim() }
        req.note?.let { entity.note = it }
        return meaningRepository.save(entity)
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = get(id)
        meaningRepository.delete(entity)
    }
}