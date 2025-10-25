package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerRequest
import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerResponse
import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeLogDto
import com.ingilizce.egitimYDS.domain.dtos.word.WordDto
import com.ingilizce.egitimYDS.domain.entities.PracticeLog
import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import com.ingilizce.egitimYDS.mappers.PracticeMapper
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.services.PracticeService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/v1/practice")
@Tag(name = "Practice", description = "User Practice Operations")
class PracticeController(
    private val service: PracticeService
) {

    @PostMapping("/answer")
    fun answer(
        @RequestAttribute("userId") userId: Long = 0,
        @RequestBody req: PracticeAnswerRequest
    ): ResponseEntity<PracticeAnswerResponse> {
        val result: PracticeAnswerResponse = service.answer(userId, req)
        return ResponseEntity.ok(result)
    }

    @GetMapping("/due")
    fun dueWords(
        @RequestAttribute("userId") userId: Long = 0,
        @PageableDefault(size = 10, sort=["nextReviewAt"], direction= Sort.Direction.ASC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<WordDto>> {
        val page: Page<UserWordStat> = service.dueWords(userId, pageable)
        val pageDto: Page<WordDto> = page.map { WordMapper.toDto(it.word) }
        return ResponseEntity.ok(pageDto)
    }

    @GetMapping("/logs")
    fun logs(
        @RequestAttribute("userId") userId: Long = 0,
        @PageableDefault(size = 10, sort = ["createdAt"], direction = Sort.Direction.DESC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<PracticeLogDto>> {
        val page: Page<PracticeLog> = service.logs(userId, pageable)
        val pageDto: Page<PracticeLogDto> = page.map(PracticeMapper::toLogDto)
        return ResponseEntity.ok(pageDto)
    }
}