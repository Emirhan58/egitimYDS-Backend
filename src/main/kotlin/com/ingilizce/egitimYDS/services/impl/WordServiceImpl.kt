package com.ingilizce.egitimYDS.services.impl

import com.fasterxml.jackson.databind.ObjectMapper
import com.ingilizce.egitimYDS.domain.dtos.word.BulkImportResultDto
import com.ingilizce.egitimYDS.domain.dtos.word.RowErrorDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.ClamAVScanner
import com.ingilizce.egitimYDS.services.WordService
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.multipart.MultipartFile

@Service
class WordServiceImpl(
    private val wordRepository: WordRepository,
    private val clamAVScanner: ClamAVScanner,
    private val objectMapper: ObjectMapper
) : WordService {

    @Transactional
    override fun create(request: WordCreateRequest): Word {
        if (wordRepository.findByTextEnIgnoreCase(request.textEn) != null) {
            throw IllegalArgumentException("Word already exists: ${request.textEn}")
        }
        val entity = Word(
            textEn = request.textEn.trim(),
            partOfSpeech = request.partOfSpeech?.name,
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
    override fun search(search: String, partOfSpeech: String?, pageable: Pageable): Page<Word> {
        val q = search.trim().ifBlank { null }       // string ya da null
        val pattern = q?.lowercase()?.let { "%$it%" } // JPQL’de LIKE :pattern
        val normalizedPos = partOfSpeech?.trim()?.lowercase()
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

        request.partOfSpeech?.let { entity.partOfSpeech = it.name }
        request.difficulty?.let { entity.difficulty = it }

        return wordRepository.save(entity)
    }

    @Transactional
    override fun delete(id: Long) {
        val entity = getById(id)
        wordRepository.delete(entity)
    }

    @Transactional
    override fun importJson(file: MultipartFile, dryRun: Boolean): BulkImportResultDto {
        if (file.isEmpty) throw IllegalArgumentException("Dosya boş")
        // (opsiyonel) güvenlik taraması
        clamAVScanner.scan(file.bytes)

        // JSON dizisi bekliyoruz: [ {textEn, partOfSpeech, difficulty}, ... ]
        val list: List<WordCreateRequest> = try {
            objectMapper.readValue(
                file.bytes,
                object : com.fasterxml.jackson.core.type.TypeReference<List<WordCreateRequest>>() {}
            )
        } catch (ex: Exception) {
            throw IllegalArgumentException("Geçersiz JSON formatı: ${ex.message}")
        }

        val errors = mutableListOf<RowErrorDto>()
        val toInsert = mutableListOf<Word>()

        list.forEachIndexed { idx, it ->
            // Basit alan kontrolleri
            val text = it.textEn?.trim()
            if (text.isNullOrBlank()) {
                errors += RowErrorDto(idx, "textEn boş olamaz")
                return@forEachIndexed
            }
            if (text.length > 128) {
                errors += RowErrorDto(idx, "textEn 128 karakterden uzun", text)
                return@forEachIndexed
            }
            if (it.partOfSpeech != null && it.partOfSpeech.name.length > 32) {
                errors += RowErrorDto(idx, "partOfSpeech 32 karakterden uzun", text)
                return@forEachIndexed
            }
            if (it.difficulty !in 1..10) {
                errors += RowErrorDto(idx, "difficulty 1..10 aralığında olmalı", text)
                return@forEachIndexed
            }
            // Tekilleştirme (DB’de var mı?)
            if (wordRepository.existsByTextEnIgnoreCase(text)) {
                // duplicate ⇒ skip
                errors += RowErrorDto(idx, "Zaten var: $text", text)
                return@forEachIndexed
            }
            // Bu batch içinde tekrar varsa onu da engelle
            if (toInsert.any { w -> w.textEn.equals(text, ignoreCase = true) }) {
                errors += RowErrorDto(idx, "Batch içinde mükerrer: $text", text)
                return@forEachIndexed
            }

            toInsert += Word(
                textEn = text,
                partOfSpeech = it.partOfSpeech?.name?.uppercase()?.ifBlank { null },
                difficulty = it.difficulty
            )
        }

        val saved = if (dryRun) emptyList() else wordRepository.saveAll(toInsert)
        return BulkImportResultDto(
            total = list.size,
            inserted = saved.size,
            skipped = list.size - saved.size,
            errors = errors,
            items = saved.map(WordMapper::toDto)
        )
    }
}
