package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.dashboard.DailyTrendDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.DashboardOverviewDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.PosPerformanceDto
import com.ingilizce.egitimYDS.repositories.PracticeLogRepository
import com.ingilizce.egitimYDS.repositories.UserWordStatRepository
import com.ingilizce.egitimYDS.services.PracticeAnalyticsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class PracticeAnalyticsServiceImpl(
    private val logRepo: PracticeLogRepository,
    private val statRepo: UserWordStatRepository
) : PracticeAnalyticsService {
    @Transactional(readOnly = true)
    override fun getOverview(userId: Long): DashboardOverviewDto {
        val stats = statRepo.findAllByUserId(userId)
        if (stats.isEmpty()) return DashboardOverviewDto(0,0,0,0.0,0.0,0.0)

        val totalCorrect = stats.sumOf { it.correctCount.toLong() }
        val totalWrong   = stats.sumOf { it.wrongCount.toLong() }
        val total = totalCorrect + totalWrong
        val accuracy = if (total > 0) totalCorrect.toDouble() / total else 0.0
        val avgEasiness = stats.map { it.easiness }.average()
        val avgInterval = stats.map { it.intervalDays }.average()

        return DashboardOverviewDto(total, totalCorrect, totalWrong, accuracy, avgEasiness, avgInterval)
    }

    @Transactional(readOnly = true)
    override fun getDailyTrend(userId: Long): List<DailyTrendDto> {
        val last7Days = LocalDate.now().minusDays(6)
        val logs = logRepo.findByUserIdAndCreatedAtAfter(userId, last7Days.atStartOfDay())
        val grouped = logs.groupBy { it.createdAt.toLocalDate() }

        return grouped.entries
            .sortedBy { it.key }
            .map { (date, list) ->
                val correct = list.count { it.isCorrect }.toLong()
                val wrong = list.size - correct
                val acc = if (list.isNotEmpty()) correct.toDouble() / list.size else 0.0
                DailyTrendDto(date.toString(), correct, wrong, acc)
            }
    }

    @Transactional(readOnly = true)
    override fun getPosPerformance(userId: Long): List<PosPerformanceDto> {
        val logs = logRepo.findByUserIdWithWord(userId)
        val grouped = logs.groupBy { it.word.partOfSpeech ?: "unknown" }

        return grouped.map { (pos, list) ->
            val correct = list.count { it.isCorrect }.toLong()
            val total = list.size.toLong()
            val acc = if (total > 0) correct.toDouble() / total else 0.0
            PosPerformanceDto(pos, total, correct, acc)
        }.sortedByDescending { it.accuracy }
    }
}