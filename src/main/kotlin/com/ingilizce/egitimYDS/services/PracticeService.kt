package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerRequest
import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerResponse
import com.ingilizce.egitimYDS.domain.entities.PracticeLog
import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PracticeService {
    fun answer(userId: Long, req: PracticeAnswerRequest): PracticeAnswerResponse
    fun dueWords(userId: Long, pageable: Pageable): Page<UserWordStat>
    fun logs(userId: Long, pageable: Pageable): Page<PracticeLog>
}