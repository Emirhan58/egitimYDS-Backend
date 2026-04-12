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
import com.ingilizce.egitimYDS.repositories.UserRepository
import com.ingilizce.egitimYDS.repositories.UserWordStatRepository
import com.ingilizce.egitimYDS.services.AdvancedAnalyticsService
import jakarta.persistence.EntityNotFoundException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class AdvancedAnalyticsServiceImpl(
    private val logRepo: PracticeLogRepository,
    private val statRepo: UserWordStatRepository,
    private val userRepo: UserRepository,
    @param:Value("\${app.analytics.leechMinWrong:5}") private val defaultLeechMinWrong: Int,
    @param:Value("\${app.analytics.masterEf:2.6}")  private val defaultMasterEf: Double,
    @param:Value("\${app.analytics.masterReps:5}")  private val defaultMasterReps: Int,
    @param:Value("\${app.analytics.masterMinInterval:10}") private val defaultMasterMinInterval: Int
): AdvancedAnalyticsService {

    @Transactional(readOnly = true)
    override fun build(
        userId: Long,
        days: Int?,            // ex: 30 (default 30)
        from: LocalDate?,      // optional
        to: LocalDate?,        // optional
        pos: String?,          // ex: "verb"
        leechMinWrong: Int?,   // override eşikleri
        masterEf: Double?,
        masterReps: Int?,
        masterMinInterval: Int?
    ): AdvancedAnalyticsDto {
        userRepo.findById(userId).orElseThrow { EntityNotFoundException("User Not Found") }

        val (fromDt, toDt) = resolveRange(days, from, to) // [from 00:00, to 00:00)
        val posLower = pos?.trim()?.lowercase()

        val retention7  = retention(userId, 7,  fromDt.toLocalDate(), toDt)
        val retention14 = retention(userId, 14, fromDt.toLocalDate().coerceAtLeast(LocalDate.now().minusDays(13)), toDt)
        val retention30 = retention(userId, 30, fromDt.toLocalDate().coerceAtLeast(LocalDate.now().minusDays(29)), toDt)

        val streak = streak(userId) // 90 günlük sabit bakıyoruz; istersen parametreleştiririz

        val leeches = leeches(userId, leechMinWrong ?: defaultLeechMinWrong, posLower)

        val mastered = statRepo.mastered(
            userId,
            masterEf ?: defaultMasterEf,
            masterReps ?: defaultMasterReps,
            masterMinInterval ?: defaultMasterMinInterval,
            posLower
        ).map {
            MasteredDto(
                word = WordMapper.toDto(it.word),
                repetitions = it.repetitions,
                easiness = it.easiness,
                intervalDays = it.intervalDays
            )
        }

        val heat = heatmap(userId, fromDt, toDt)

        val rt = responseTimeStats(userId, fromDt, toDt)

        val due = dueBuckets(userId)

        return AdvancedAnalyticsDto(
            retention7, retention14, retention30,
            streak, leeches, mastered, heat, rt, due
        )
    }

    private fun resolveRange(days: Int?, from: LocalDate?, to: LocalDate?): Pair<LocalDateTime, LocalDateTime> {
        return when {
            from != null && to != null -> from.atStartOfDay() to to.plusDays(1).atStartOfDay()
            days != null -> {
                val end = LocalDate.now().plusDays(1).atStartOfDay()
                val start = end.minusDays(days.toLong())
                start to end
            }
            else -> { // default 30 gün
                val end = LocalDate.now().plusDays(1).atStartOfDay()
                val start = end.minusDays(30)
                start to end
            }
        }
    }

    // ---------- Retention ----------
    private fun retention(userId: Long, window: Int, windowStart: LocalDate, to: LocalDateTime): RetentionDto {
        val from = windowStart.atStartOfDay()
        val rows = logRepo.countPerDayNative(userId, from, to)
        val daysActive = rows.size
        return RetentionDto(
            windowDays = window,
            activeDays = daysActive,
            totalDays  = window,
            retentionRate = if (window > 0) daysActive.toDouble() / window else 0.0
        )
    }

    // ---------- Streak (son 90 gün) ----------
    private fun streak(userId: Long): StreakDto {
        val lookback = LocalDate.now().minusDays(89)
        val rows = logRepo.countPerDayNative(userId, lookback.atStartOfDay(), LocalDate.now().plusDays(1).atStartOfDay())
        val days = rows.map { (it[0] as java.sql.Date).toLocalDate() }.toSet()

        var cur = 0
        var d = LocalDate.now()
        while (days.contains(d)) { cur++; d = d.minusDays(1) }

        var longest = 0; var tmp = 0; var p = lookback
        while (!p.isAfter(LocalDate.now())) {
            if (days.contains(p)) { tmp++; if (tmp > longest) longest = tmp } else { tmp = 0 }
            p = p.plusDays(1)
        }
        return StreakDto(cur, longest)
    }

    // ---------- Leeches (pos filtresi destekli) ----------
    @Transactional(readOnly = true)
    override fun leeches(userId: Long, minWrong: Int, posLower: String?): List<LeechDto> {
        userRepo.findById(userId).orElseThrow { EntityNotFoundException("User Not Found") }
        val stats = statRepo.findAllByUserId(userId)
            .filter { posLower == null || it.word.partOfSpeech?.lowercase() == posLower }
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
    private fun heatmap(userId: Long, from: LocalDateTime, to: LocalDateTime): List<HeatCellDto> {
        return logRepo.heatmapNative(userId, from, to).map {
            val dow0to6 = (it[0] as Number).toInt()
            val hour    = (it[1] as Number).toInt()
            val cnt     = (it[2] as Number).toLong()
            val dow = if (dow0to6 == 0) 7 else dow0to6
            HeatCellDto(dow, hour, cnt)
        }
    }

    // ---------- Response times ----------
    private fun responseTimeStats(userId: Long, from: LocalDateTime, to: LocalDateTime): ResponseTimeStatsDto {
        val times = logRepo.responseTimes(userId, from, to)
        if (times.isEmpty()) return ResponseTimeStatsDto(0, null, null, null)
        val cnt = times.size.toLong()
        val avg = times.average()
        fun percentile(p: Double): Int {
            if (times.isEmpty()) return 0
            val idx = kotlin.math.ceil(p * times.size).toInt() - 1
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