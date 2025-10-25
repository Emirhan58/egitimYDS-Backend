package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymDto
import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Synonym
import com.ingilizce.egitimYDS.mappers.SynonymMapper
import com.ingilizce.egitimYDS.services.SynonymService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin/synonyms")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Synonym", description = "Admin Synonym Operations")
class AdminSynonymController(
    private val synonymService: SynonymService
) {

    @PostMapping
    fun create(@Valid @RequestBody req: SynonymCreateRequest): ResponseEntity<SynonymDto> {
        val saved: Synonym = synonymService.create(req)
        val dto: SynonymDto = SynonymMapper.toDto(saved)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(dto)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody req: SynonymUpdateRequest
    ): ResponseEntity<SynonymDto> {
        val updated: Synonym = synonymService.update(id, req)
        val dto: SynonymDto = SynonymMapper.toDto(updated)
        return ResponseEntity.ok(dto)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        synonymService.delete(id)
        return ResponseEntity.noContent().build()
    }
}