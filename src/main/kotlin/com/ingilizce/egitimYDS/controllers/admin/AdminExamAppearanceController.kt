package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceDto
import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import com.ingilizce.egitimYDS.mappers.ExamAppearanceMapper
import com.ingilizce.egitimYDS.services.ExamAppearanceService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin/exams")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin ExamAppearance", description = "Admin Exam Appearance Operations")
class AdminExamAppearanceController(
    private val service: ExamAppearanceService
) {
    @PostMapping
    fun create(@Valid @RequestBody req: ExamAppearanceCreateRequest): ResponseEntity<ExamAppearanceDto> {
        val saved: ExamAppearance = service.create(req)
        val dto: ExamAppearanceDto = ExamAppearanceMapper.toDto(saved)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(dto)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody req: ExamAppearanceUpdateRequest
    ): ResponseEntity<ExamAppearanceDto> {
        val updated: ExamAppearance = service.update(id, req)
        val dto: ExamAppearanceDto = ExamAppearanceMapper.toDto(updated)
        return ResponseEntity.ok(dto)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
