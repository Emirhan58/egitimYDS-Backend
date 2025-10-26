package com.ingilizce.egitimYDS.services


import com.ingilizce.egitimYDS.domain.dtos.word.BulkImportResultDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Word
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.multipart.MultipartFile

interface WordService {
    fun create(request: WordCreateRequest): Word
    fun getById(id: Long): Word
    fun getByText(textEn: String): Word?
    fun search(search: String, partOfSpeech: String?, pageable: Pageable): Page<Word>
    fun update(id: Long, request: WordUpdateRequest): Word
    fun delete(id: Long)
    fun importJson(file: MultipartFile, dryRun: Boolean = false): BulkImportResultDto
    fun importJsonFlexible(file: MultipartFile, dryRun: Boolean = false, mode: String = "lenient"): BulkImportResultDto
}