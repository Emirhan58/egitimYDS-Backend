package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.PracticeLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface PracticeLogRepository : JpaRepository<PracticeLog, Long>  {
    fun findAllByUserId(userId: Long, pageable: Pageable): Page<PracticeLog>
    fun findByUserIdAndCreatedAtAfter(userId: Long, date: LocalDateTime): List<PracticeLog>

    @EntityGraph(attributePaths = ["word"])
    @Query("SELECT l FROM PracticeLog l WHERE l.userId = :userId")
    fun findByUserIdWithWord(@Param("userId") userId: Long): List<PracticeLog>
}