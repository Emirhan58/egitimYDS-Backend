package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.WordService
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Service
class WordServiceImpl(
    private val wordRepository: WordRepository
) : WordService {

    @Transactional
    override fun create(request: WordCreateRequest): Word {
        if (wordRepository.findByTextEnIgnoreCase(request.textEn) != null) {
            throw IllegalArgumentException("Word already exists: ${request.textEn}")
        }
        val entity = Word(
            textEn = request.textEn.trim(),
            partOfSpeech = request.partOfSpeech?.trim(),
            difficulty = request.difficulty
        )
        return wordRepository.save(entity)
    }

    @Transactional(readOnly = true)
    override fun getById(id: Long): Word =
        wordRepository.findById(id).orElseThrow {
            EntityNotFoundException("Word not found with id: $id")
        }

    @Transactional(readOnly = true)
    override fun getByText(textEn: String): Word? =
        wordRepository.findByTextEnIgnoreCase(textEn.trim())

    @Transactional(readOnly = true)
    override fun search(search: String, pos: String?, pageable: Pageable): Page<Word> {
        val q = search.trim().ifBlank { null }       // string ya da null
        val pattern = q?.lowercase()?.let { "%$it%" } // JPQL’de LIKE :pattern
        val normalizedPos = pos?.trim()?.lowercase()
        return wordRepository.searchByTextEnAndPos(pattern, normalizedPos, pageable)
    }

    @Transactional
    override fun update(id: Long, request: WordUpdateRequest): Word {
        val entity = getById(id)

        request.textEn?.let { newText ->
            val existing = wordRepository.findByTextEnIgnoreCase(newText.trim())
            if (existing != null && existing.id != id) {
                throw IllegalArgumentException("Another word already uses text: $newText")
            }
            entity.textEn = newText.trim()
        }

        request.partOfSpeech?.let { entity.partOfSpeech = it.trim() }
        request.difficulty?.let { entity.difficulty = it }

        return wordRepository.save(entity)
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = getById(id)
        wordRepository.delete(entity)
    }
}
