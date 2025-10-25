package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface UserWordStatRepository : JpaRepository<UserWordStat, Long> {
    fun findByUserIdAndWordId(userId: Long, wordId: Long): UserWordStat?
    fun findAllByUserIdAndNextReviewAtBefore(userId: Long, time: LocalDateTime, pageable: Pageable): Page<UserWordStat>
    fun findAllByUserId(userId: Long): List<UserWordStat>
    // Mastered: EF ve repetition eşiklerini geçenler
    @EntityGraph(attributePaths = ["word"])
    @Query("""
      SELECT s FROM UserWordStat s
      WHERE s.userId = :userId
        AND s.easiness >= :ef
        AND s.repetitions >= :reps
        AND s.intervalDays >= :minInterval
        AND (:posLower IS NULL OR LOWER(s.word.partOfSpeech) = :posLower)
    """)
    fun mastered(
        @Param("userId") userId: Long,
        @Param("ef") ef: Double,
        @Param("reps") reps: Int,
        @Param("minInterval") minInterval: Int,
        @Param("posLower") posLower: String?
    ): List<UserWordStat>

    @Query("""
      SELECT s FROM UserWordStat s
      WHERE s.userId = :userId
        AND s.nextReviewAt IS NOT NULL
    """)
    fun allWithNextReview(@Param("userId") userId: Long): List<UserWordStat>
}