package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningDto
import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import com.ingilizce.egitimYDS.domain.enums.PartOfSpeech
import com.ingilizce.egitimYDS.mappers.MeaningMapper
import com.ingilizce.egitimYDS.services.MeaningService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/meanings")
@Tag(name = "Meaning", description = "Meaning Operations")
class MeaningController(
    private val meaningService: MeaningService
) {
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<MeaningDto> {
        val entity: MeaningTr = meaningService.get(id)
        val dto: MeaningDto = MeaningMapper.toDto(entity)
        return ResponseEntity.ok(dto)
    }

    @GetMapping
    fun search(
        @RequestParam(defaultValue = "") search: String,
        @RequestParam(required = false) partOfSpeech: PartOfSpeech?,
        @PageableDefault(size = 10, sort = ["meaningTr"], direction = Sort.Direction.ASC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<MeaningDto>> {
        val page: Page<MeaningTr> = meaningService.search(search, partOfSpeech?.name, pageable)
        val pageDto: Page<MeaningDto> = page.map(MeaningMapper::toDto)
        return ResponseEntity.ok(pageDto)
    }
}