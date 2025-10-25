package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface UserWordStatRepository : JpaRepository<UserWordStat, Long> {
    fun findByUserIdAndWordId(userId: Long, wordId: Long): UserWordStat?
    fun findAllByUserIdAndNextReviewAtBefore(userId: Long, time: LocalDateTime, pageable: Pageable): Page<UserWordStat>
    fun findAllByUserId(userId: Long): List<UserWordStat>
}