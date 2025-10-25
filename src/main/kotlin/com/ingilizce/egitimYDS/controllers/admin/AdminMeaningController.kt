package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningDto
import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import com.ingilizce.egitimYDS.mappers.MeaningMapper
import com.ingilizce.egitimYDS.services.MeaningService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin/meanings")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Meaning", description = "Admin Meaning Operations")
class AdminMeaningController(
    private val meaningService: MeaningService
) {
    @PostMapping
    fun create(@Valid @RequestBody req: MeaningCreateRequest): ResponseEntity<MeaningDto> {
        val saved: MeaningTr = meaningService.create(req)
        val dto: MeaningDto = MeaningMapper.toDto(saved)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(dto)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody req: MeaningUpdateRequest
    ): ResponseEntity<MeaningDto> {
        val updated: MeaningTr = meaningService.update(id, req)
        val dto: MeaningDto = MeaningMapper.toDto(updated)
        return ResponseEntity.ok(dto)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        meaningService.delete(id)
        return ResponseEntity.noContent().build()
    }
}