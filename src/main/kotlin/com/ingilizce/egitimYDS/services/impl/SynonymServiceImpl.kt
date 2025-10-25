package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Synonym
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.domain.enums.SynonymType
import com.ingilizce.egitimYDS.repositories.SynonymRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.SynonymService
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SynonymServiceImpl(
    private val synonymRepository: SynonymRepository,
    private val wordRepository: WordRepository
) : SynonymService {

    @Transactional
    override fun create(req: SynonymCreateRequest): Synonym {
        if (req.wordId == req.synonymWordId) {
            throw IllegalArgumentException("wordId and synonymWordId cannot be the same")
        }

        val word: Word = wordRepository.findById(req.wordId)
            .orElseThrow { EntityNotFoundException("Word not found: ${req.wordId}") }
        val syn: Word = wordRepository.findById(req.synonymWordId)
            .orElseThrow { EntityNotFoundException("Word not found: ${req.synonymWordId}") }

        val exists = synonymRepository.existsByWordIdAndSynonymWordIdAndType(word.id!!, syn.id!!, req.type)
        if (exists) throw IllegalArgumentException("Synonym pair already exists")

        val entity = Synonym(
            word = word,
            synonymWord = syn,
            type = req.type
        )
        return synonymRepository.save(entity)
    }

    @Transactional(readOnly = true)
    override fun get(id: Long): Synonym =
        synonymRepository.findById(id).orElseThrow {
            EntityNotFoundException("Synonym not found with id: $id")
        }

    @Transactional(readOnly = true)
    override fun search(search: String, wordId: Long?, type: SynonymType?, pageable: Pageable): Page<Synonym> {
        val q = search.trim().ifBlank { null }
        val pattern = q?.lowercase()?.let { "%$it%" }
        return synonymRepository.search(wordId, type, pattern, pageable)
    }

    @Transactional
    override fun update(id: Long, req: SynonymUpdateRequest): Synonym {
        val entity = get(id)
        req.type?.let { entity.type = it }
        return synonymRepository.save(entity)
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = get(id)
        synonymRepository.delete(entity)
    }
}