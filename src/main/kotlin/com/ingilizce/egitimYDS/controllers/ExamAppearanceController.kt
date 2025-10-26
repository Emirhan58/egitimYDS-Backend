package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.exam.ExamAppearanceDto
import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import com.ingilizce.egitimYDS.domain.enums.PartOfSpeech
import com.ingilizce.egitimYDS.mappers.ExamAppearanceMapper
import com.ingilizce.egitimYDS.services.ExamAppearanceService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/exams")
@Tag(name = "ExamAppearance", description = "Exam Appearance Operations")
class ExamAppearanceController(
    private val service: ExamAppearanceService
) {
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<ExamAppearanceDto> {
        val entity: ExamAppearance = service.get(id)
        val dto: ExamAppearanceDto = ExamAppearanceMapper.toDto(entity)
        return ResponseEntity.ok(dto)
    }

    @GetMapping
    fun search(
        @RequestParam(defaultValue = "") search: String,
        @RequestParam(required = false) wordId: Long?,
        @RequestParam(required = false) year: Int?,
        @RequestParam(required = false) examName: String?,
        @RequestParam(required = false) partOfSpeech: PartOfSpeech?,
        @PageableDefault(size = 10, sort = ["examYear","examName"], direction = Sort.Direction.DESC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<ExamAppearanceDto>> {
        val page: Page<ExamAppearance> = service.search(search, wordId, year, examName, partOfSpeech?.name, pageable)
        val pageDto: Page<ExamAppearanceDto> = page.map(ExamAppearanceMapper::toDto)
        return ResponseEntity.ok(pageDto)
    }
}