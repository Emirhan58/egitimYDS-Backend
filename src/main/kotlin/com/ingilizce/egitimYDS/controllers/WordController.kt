package com.ingilizce.egitimYDS.controllers


import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.domain.enums.PartOfSpeech
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.services.WordService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
@RestController
@RequestMapping("/api/v1/words")
@Tag(name = "Word", description = "Word Operations")
class WordController(
    private val wordService: WordService
) {

    @GetMapping("/{id}")
    fun get(
        @PathVariable id: Long
    ): ResponseEntity<WordDto> {
        val entity: Word = wordService.getById(id)
        val dto: WordDto = WordMapper.toDto(entity)
        return ResponseEntity.ok(dto)
    }

    @GetMapping
    fun search(
        @RequestParam(defaultValue = "") search: String,
        @RequestParam(required = false) partOfSpeech: PartOfSpeech?,
        @PageableDefault(size = 10, sort = ["textEn"], direction = Sort.Direction.ASC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<WordDto>> {
        val page = wordService.search(search, partOfSpeech?.name, pageable)
        val dtoPage = page.map(WordMapper::toDto)
        return ResponseEntity.ok(dtoPage)
    }
}