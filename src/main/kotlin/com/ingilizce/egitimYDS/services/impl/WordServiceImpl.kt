package com.ingilizce.egitimYDS.services.impl

import com.fasterxml.jackson.databind.ObjectMapper
import com.ingilizce.egitimYDS.domain.dtos.json.MeaningTrImportItem
import com.ingilizce.egitimYDS.domain.dtos.json.WordImportItem
import com.ingilizce.egitimYDS.domain.dtos.word.BulkImportResultDto
import com.ingilizce.egitimYDS.domain.dtos.word.RowErrorDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.repositories.ExamAppearanceRepository
import com.ingilizce.egitimYDS.repositories.MeaningRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
// import com.ingilizce.egitimYDS.services.ClamAVScanner
import com.ingilizce.egitimYDS.services.UserWordStatsInitService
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
    // private val clamAVScanner: ClamAVScanner,
    private val objectMapper: ObjectMapper,
    private val meaningRepository: MeaningRepository,
    private val examAppearanceRepository: ExamAppearanceRepository,
    private val userWordStatsInitService: UserWordStatsInitService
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
        val saved = wordRepository.save(entity)
        userWordStatsInitService.initStatsForNewWords(listOf(saved.id!!))
        return saved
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
        // clamAVScanner.scan(file.bytes)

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

        val saved = if (dryRun) emptyList() else {
            val inserted = wordRepository.saveAll(toInsert)
            val newWordIds = inserted.mapNotNull { it.id }
            if (newWordIds.isNotEmpty()) {
                userWordStatsInitService.initStatsForNewWords(newWordIds)
            }
            inserted
        }
        return BulkImportResultDto(
            total = list.size,
            inserted = saved.size,
            skipped = list.size - saved.size,
            errors = errors,
            items = saved.map(WordMapper::toDto)
        )
    }


    @Transactional
    override fun importJsonFlexible(file: MultipartFile, dryRun: Boolean, mode: String): BulkImportResultDto {
        if (file.isEmpty) throw IllegalArgumentException("Dosya boş")
        // clamAVScanner.scan(file.bytes)

        val items: List<WordImportItem> = try {
            objectMapper.readValue(
                file.bytes,
                object : com.fasterxml.jackson.core.type.TypeReference<List<WordImportItem>>() {}
            )
        } catch (ex: Exception) {
            throw IllegalArgumentException("Geçersiz JSON: ${ex.message}")
        }

        val errors = mutableListOf<RowErrorDto>()
        val createdWords = mutableListOf<Word>()
        var insertedCount = 0
        var skipped = 0

        items.forEachIndexed { idx, item ->
            try {
                val text = item.textEn.trim()
                if (text.isEmpty()) throw IllegalArgumentException("textEn boş")

                val pos  = item.partOfSpeech?.trim()?.ifBlank { null }
                val diff = (item.difficulty ?: 1).coerceIn(1, 5)

                // Var mı?
                val existing = wordRepository.findByTextEnIgnoreCase(text)
                val word = if (existing != null) {
                    skipped++
                    existing
                } else {
                    val w = Word(textEn = text, partOfSpeech = pos, difficulty = diff)
                    if (!dryRun) {
                        val saved = wordRepository.save(w)
                        userWordStatsInitService.initStatsForNewWords(listOf(saved.id!!))
                        saved
                    } else w
                }

                // Meanings (string + object karışık)
                val incomingMeanings: List<MeaningTrImportItem> = (item.meaningsTr ?: emptyList()).mapNotNull { any ->
                    when (any) {
                        is String -> MeaningTrImportItem(meaningTr = any.trim())
                        is Map<*, *> -> try {
                            objectMapper.convertValue(any, MeaningTrImportItem::class.java)
                        } catch (_: Exception) { null }
                        else -> null
                    }
                }
                    .map { it.copy(meaningTr = it.meaningTr.trim()) }
                    .filter { it.meaningTr.isNotEmpty() }
                    .distinctBy { it.meaningTr.lowercase() }

                if (!dryRun && incomingMeanings.isNotEmpty()) {
                    // mevcut anlamları çekip, sadece yeni olanları ekleyelim
                    val existingMeaningsLC = meaningRepository.findByWordId(word.id ?: -1)
                        .map { it.meaningTr.lowercase() }
                        .toSet()

                    incomingMeanings
                        .filter { it.meaningTr.lowercase() !in existingMeaningsLC }
                        .forEach { m ->
                            meaningRepository.save(
                                MeaningTr(
                                    word = word,
                                    meaningTr = m.meaningTr,
                                    register = m.register?.takeIf { it.isNotBlank() },
                                    note = m.note?.takeIf { it.isNotBlank() }
                                )
                            )
                        }
                }

                // Exams
                val incomingExams = item.exams ?: emptyList()
                if (!dryRun && incomingExams.isNotEmpty()) {
                    // mevcut exam görünüm seti (case-insensitive kıyas)
                    val existingExams = examAppearanceRepository.findByWordId(word.id ?: -1).map {
                        Triple(
                            it.examName.lowercase(),
                            it.examYear,
                            it.examPart?.lowercase()
                        )
                    }.toSet()

                    incomingExams.forEach { ex ->
                        val key = Triple(ex.examName.trim().lowercase(), ex.examYear, ex.examPart?.trim()?.lowercase())
                        if (key !in existingExams) {
                            examAppearanceRepository.save(
                                ExamAppearance(
                                    word = word,
                                    examName = ex.examName.trim(),
                                    examYear = ex.examYear,
                                    examPart = ex.examPart?.trim(),
                                    reference = ex.reference?.trim()
                                )
                            )
                        }
                    }
                }

                createdWords += word
                if (existing == null) insertedCount++

            } catch (e: Exception) {
                if (mode.equals("strict", true)) throw e
                errors += RowErrorDto(idx, e.message ?: "Bilinmeyen hata", item.textEn)
            }
        }

        return BulkImportResultDto(
            total = items.size,
            inserted = insertedCount,
            skipped = skipped,
            errors = errors,
            items = createdWords.distinctBy { (it.id ?: -1L) to it.textEn }.map(WordMapper::toDto)
        )
    }
}
