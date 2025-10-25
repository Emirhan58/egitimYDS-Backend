package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerRequest
import com.ingilizce.egitimYDS.domain.dtos.practice.PracticeAnswerResponse
import com.ingilizce.egitimYDS.domain.entities.PracticeLog
import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import com.ingilizce.egitimYDS.repositories.PracticeLogRepository
import com.ingilizce.egitimYDS.repositories.UserWordStatRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.PracticeService
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import kotlin.math.roundToInt

@Service
class PracticeServiceImpl(
    private val wordRepo: WordRepository,
    private val statRepo: UserWordStatRepository,
    private val logRepo: PracticeLogRepository
) : PracticeService {
    @Transactional
    override fun answer(userId: Long, req: PracticeAnswerRequest): PracticeAnswerResponse {
        val word = wordRepo.findById(req.wordId)
            .orElseThrow { EntityNotFoundException("Word not found") }

        val stat = statRepo.findByUserIdAndWordId(userId, req.wordId)
            ?: UserWordStat(userId = userId, word = word)

        // SM-2 fundamental formula
        val q = if (req.isCorrect) 5 else 2
        val newEasiness = (stat.easiness + 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)).coerceAtLeast(1.3)
        val nextInterval = when {
            !req.isCorrect -> 1
            stat.repetitions == 0 -> 1
            stat.repetitions == 1 -> 6
            else -> (stat.intervalDays * newEasiness).roundToInt()
        }

        stat.easiness = newEasiness
        stat.intervalDays = nextInterval
        stat.repetitions = if (req.isCorrect) stat.repetitions + 1 else 0
        stat.lastPracticed = LocalDateTime.now()
        stat.nextReviewAt = stat.lastPracticed!!.plusDays(nextInterval.toLong())

        if (req.isCorrect) stat.correctCount++ else stat.wrongCount++
        statRepo.save(stat)

        // log record
        val log = PracticeLog(
            userId = userId,
            word = word,
            isCorrect = req.isCorrect,
            responseMs = req.responseMs,
            score = if (req.isCorrect) newEasiness else 0.0
        )
        logRepo.save(log)

        return PracticeAnswerResponse(
            wordId = req.wordId,
            isCorrect = req.isCorrect,
            nextReviewAt = stat.nextReviewAt.toString(),
            intervalDays = nextInterval,
            easiness = newEasiness,
            repetitions = stat.repetitions
        )
    }

    @Transactional(readOnly = true)
    override fun dueWords(userId: Long, pageable: Pageable): Page<UserWordStat> {
        val now = LocalDateTime.now()
        return statRepo.findAllByUserIdAndNextReviewAtBefore(userId, now, pageable)
    }

    @Transactional(readOnly = true)
    override fun logs(userId: Long, pageable: Pageable): Page<PracticeLog> =
        logRepo.findAllByUserId(userId, pageable)
}