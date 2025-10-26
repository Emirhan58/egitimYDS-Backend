package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.word.BulkImportResultDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.domain.enums.ImportMode
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.services.WordService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/admin/words")
@PreAuthorize("hasRole('ADMIN')")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Admin Word", description = "Admin Word Operations")

class AdminWordController(
    private val wordService: WordService
) {
    @PostMapping
    fun create(
        @Valid @RequestBody request: WordCreateRequest
    ): ResponseEntity<WordDto> {
        val saved: Word = wordService.create(request)
        val dto: WordDto = WordMapper.toDto(saved)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(dto)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: WordUpdateRequest
    ): ResponseEntity<WordDto> {
        val updated: Word = wordService.update(id, request)
        val dto: WordDto = WordMapper.toDto(updated)
        return ResponseEntity.ok(dto)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        wordService.delete(id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping(
        value = ["/import-json-basic"],
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    fun importJson(
        @RequestPart("file") file: MultipartFile,
        @RequestParam(defaultValue = "false") dryRun: Boolean
    ): ResponseEntity<BulkImportResultDto> {
        val result = wordService.importJson(file, dryRun)
        // dryRun=true ise 200 OK, gerçek import ise 201 Created verebiliriz
        return if (dryRun)
            ResponseEntity.ok(result)
        else ResponseEntity
            .status(HttpStatus.CREATED)
            .body(result)
    }

    @PostMapping(value = ["/import-json-advanced"], consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun importJsonFlexible(
        @RequestPart("file") file: MultipartFile,
        @RequestParam(defaultValue = "false") dryRun: Boolean,
        @RequestParam(defaultValue = "LENIENT") mode: ImportMode // "lenient" | "strict"
    ): ResponseEntity<BulkImportResultDto> {
        val result = wordService.importJsonFlexible(file, dryRun, mode.name.lowercase())
        return if (dryRun) ResponseEntity.ok(result)
        else ResponseEntity.status(HttpStatus.CREATED).body(result)
    }
}