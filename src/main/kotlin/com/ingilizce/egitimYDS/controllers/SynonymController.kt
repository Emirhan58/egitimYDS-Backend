package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymDto
import com.ingilizce.egitimYDS.domain.entities.Synonym
import com.ingilizce.egitimYDS.domain.enums.SynonymType
import com.ingilizce.egitimYDS.mappers.SynonymMapper
import com.ingilizce.egitimYDS.services.SynonymService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/synonyms")
@Tag(name = "Synonym", description = "Synonym Operations")
class SynonymController(
    private val synonymService: SynonymService
) {
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<SynonymDto> {
        val entity: Synonym = synonymService.get(id)
        val dto: SynonymDto = SynonymMapper.toDto(entity)
        return ResponseEntity.ok(dto)
    }

    @GetMapping
    fun search(
        @RequestParam(defaultValue = "") search: String,
        @RequestParam(required = false) wordId: Long?,
        @RequestParam(required = false) type: SynonymType?,     // EXACT | NEAR
        @PageableDefault(size = 10, sort = ["id"], direction = Sort.Direction.DESC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<SynonymDto>> {
        val page: Page<Synonym> = synonymService.search(search, wordId, type, pageable)
        val pageDto: Page<SynonymDto> = page.map(SynonymMapper::toDto)
        return ResponseEntity.ok(pageDto)
    }
}