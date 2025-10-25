package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.word.WordCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.services.WordService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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
}