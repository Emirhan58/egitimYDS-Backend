package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.dashboard.AdvancedAnalyticsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.DueBucketDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.HeatCellDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.LeechDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.MasteredDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.ResponseTimeStatsDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.RetentionDto
import com.ingilizce.egitimYDS.domain.dtos.dashboard.StreakDto
import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import com.ingilizce.egitimYDS.mappers.WordMapper
import com.ingilizce.egitimYDS.repositories.PracticeLogRepository
import com.ingilizce.egitimYDS.repositories.UserWordStatRepository
import com.ingilizce.egitimYDS.services.AdvancedAnalyticsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.ceil

@Service
class AdvancedAnalyticsServiceImpl(
    private val logRepo: PracticeLogRepository,
    private val statRepo: UserWordStatRepository
): AdvancedAnalyticsService {
    companion object {
        private const val DEFAULT_LEECH_WRONG = 5   // leech eşiği
        private const val DEFAULT_MASTER_EF = 2.6
        private const val DEFAULT_MASTER_REPS = 5
        private const val DEFAULT_MASTER_INTERVAL = 10
    }

    @Transactional(readOnly = true)
    override fun build(userId: Long): AdvancedAnalyticsDto {
        val now = LocalDate.now()
        val from30 = now.minusDays(29).atStartOfDay()
        val from14 = now.minusDays(13).atStartOfDay()
        val from7  = now.minusDays(6).atStartOfDay()

        val retention7  = retention(userId, 7,  from7.toLocalDate())
        val retention14 = retention(userId, 14, from14.toLocalDate())
        val retention30 = retention(userId, 30, from30.toLocalDate())

        val streak = streak(userId)

        val leeches = leeches(userId, DEFAULT_LEECH_WRONG)

        val masteredStats = statRepo.mastered(
            userId,
            DEFAULT_MASTER_EF,
            DEFAULT_MASTER_REPS,
            DEFAULT_MASTER_INTERVAL
        ).map {
            MasteredDto(
                word = WordMapper.toDto(it.word),
                repetitions = it.repetitions,
                easiness = it.easiness,
                intervalDays = it.intervalDays
            )
        }

        val heat = heatmap(userId, from30)

        val rt = responseTimeStats(userId, from30)

        val due = dueBuckets(userId)

        return AdvancedAnalyticsDto(
            retention7, retention14, retention30,
            streak, leeches, masteredStats, heat, rt, due
        )
    }

    // ---------- Retention ----------
    private fun retention(userId: Long, window: Int, startDate: LocalDate): RetentionDto {
        val rows = logRepo.countPerDayNative(userId, startDate.atStartOfDay())
        val daysActive = rows.size
        return RetentionDto(
            windowDays = window,
            activeDays = daysActive,
            totalDays = window,
            retentionRate = if (window > 0) daysActive.toDouble() / window else 0.0
        )
    }

    // ---------- Streak ----------
    private fun streak(userId: Long): StreakDto {
        // son 90 güne bakıp ardışık günleri hesaplayalım
        val lookback = LocalDate.now().minusDays(89)
        val rows = logRepo.countPerDayNative(userId, lookback.atStartOfDay())
        val days = rows.map { (it[0] as java.sql.Date).toLocalDate() }.toSet()

        // current streak
        var cur = 0
        var d = LocalDate.now()
        while (days.contains(d)) {
            cur++; d = d.minusDays(1)
        }

        // longest streak
        var longest = 0
        var tmp = 0
        var ptr = lookback
        while (!ptr.isAfter(LocalDate.now())) {
            if (days.contains(ptr)) {
                tmp++
                if (tmp > longest) longest = tmp
            } else {
                tmp = 0
            }
            ptr = ptr.plusDays(1)
        }
        return StreakDto(cur, longest)
    }

    // ---------- Leeches ----------
    @Transactional(readOnly = true)
    override fun leeches(userId: Long, minWrong: Int): List<LeechDto> {
        val stats = statRepo.findAllByUserId(userId)
        return stats
            .filter { it.wrongCount >= minWrong }
            .sortedWith(compareByDescending<UserWordStat> { it.wrongCount }.thenBy { it.easiness })
            .map {
                LeechDto(
                    word = WordMapper.toDto(it.word),
                    wrongCount = it.wrongCount,
                    correctCount = it.correctCount,
                    easiness = it.easiness
                )
            }
            .take(50)
    }

    // ---------- Heatmap ----------
    private fun heatmap(userId: Long, from: LocalDateTime): List<HeatCellDto> {
        return logRepo.heatmapNative(userId, from).map { arr ->
            val dow0to6 = (arr[0] as Number).toInt()       // 0=Sun..6=Sat
            val hour    = (arr[1] as Number).toInt()
            val cnt     = (arr[2] as Number).toLong()
            val dow = if (dow0to6 == 0) 7 else dow0to6     // UI için 1..7 (Mon..Sun)
            HeatCellDto(dow = dow, hour = hour, count = cnt)
        }
    }

    // ---------- Response times ----------
    private fun responseTimeStats(userId: Long, from: LocalDateTime): ResponseTimeStatsDto {
        val times = logRepo.responseTimes(userId, from)
        if (times.isEmpty()) return ResponseTimeStatsDto(0, null, null, null)
        val cnt = times.size.toLong()
        val avg = times.average()
        fun percentile(p: Double): Int {
            val idx = ceil(p * times.size).toInt() - 1
            return times[idx.coerceIn(0, times.lastIndex)]
        }
        return ResponseTimeStatsDto(
            count = cnt,
            avgMs = avg,
            p50Ms = percentile(0.50),
            p90Ms = percentile(0.90)
        )
    }

    // ---------- Due buckets ----------
    private fun dueBuckets(userId: Long): List<DueBucketDto> {
        val now = LocalDateTime.now()
        val list = statRepo.allWithNextReview(userId)
        var today = 0L; var d1 = 0L; var d3 = 0L; var d7 = 0L; var d14p = 0L
        list.forEach { s ->
            val days = Duration.between(now, s.nextReviewAt).toDays()
            when {
                days <= 0 -> today++
                days <= 1 -> d1++
                days <= 3 -> d3++
                days <= 7 -> d7++
                else -> d14p++
            }
        }
        return listOf(
            DueBucketDto("today", today),
            DueBucketDto("1d", d1),
            DueBucketDto("3d", d3),
            DueBucketDto("7d", d7),
            DueBucketDto("14d+", d14p)
        )
    }
}