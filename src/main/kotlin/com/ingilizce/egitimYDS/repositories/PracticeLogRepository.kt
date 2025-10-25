package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.PracticeLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface PracticeLogRepository : JpaRepository<PracticeLog, Long>  {
    fun findAllByUserId(userId: Long, pageable: Pageable): Page<PracticeLog>
}