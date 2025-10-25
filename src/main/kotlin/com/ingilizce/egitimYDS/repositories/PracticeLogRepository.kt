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

    // Günlük sayaç (date-bucket), parametreli aralık
    @Query(
        value = """
            SELECT (l.created_at::date) AS d, COUNT(*) AS cnt
            FROM practice_logs l
            WHERE l.user_id = :userId
              AND l.created_at >= :from
              AND l.created_at <  :to
            GROUP BY l.created_at::date
            ORDER BY d
        """,
        nativeQuery = true
    )
    fun countPerDayNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime
    ): List<Array<Any>>  // [Date, BigInteger]

    // Heatmap (dow & hour) aralıklı
    @Query(
        value = """
            SELECT EXTRACT(DOW  FROM l.created_at) AS dow,
                   EXTRACT(HOUR FROM l.created_at) AS h,
                   COUNT(*) AS cnt
            FROM practice_logs l
            WHERE l.user_id = :userId
              AND l.created_at >= :from
              AND l.created_at <  :to
            GROUP BY EXTRACT(DOW  FROM l.created_at),
                     EXTRACT(HOUR FROM l.created_at)
            ORDER BY 1, 2
        """,
        nativeQuery = true
    )
    fun heatmapNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime
    ): List<Array<Any>> // [Double, Double, BigInteger]

    // POS filtreli günlük sayaç (JOIN words)
    @Query(
        value = """
            SELECT (l.created_at::date) AS d, COUNT(*) AS cnt
            FROM practice_logs l
            JOIN words w ON w.id = l.word_id
            WHERE l.user_id = :userId
              AND l.created_at >= :from
              AND l.created_at <  :to
              AND (:posLower IS NULL OR LOWER(w.part_of_speech) = :posLower)
            GROUP BY l.created_at::date
            ORDER BY d
        """,
        nativeQuery = true
    )
    fun countPerDayWithPosNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime,
        @Param("posLower") posLower: String?
    ): List<Array<Any>>

    // POS performansı (toplam/correct)
    @Query(
        value = """
            SELECT COALESCE(w.part_of_speech,'unknown') AS pos,
                   COUNT(*) AS total,
                   COUNT(*) FILTER (WHERE l.is_correct) AS correct
            FROM practice_logs l
            JOIN words w ON w.id = l.word_id
            WHERE l.user_id = :userId
              AND l.created_at >= :from
              AND l.created_at <  :to
            GROUP BY COALESCE(w.part_of_speech,'unknown')
            ORDER BY correct::decimal/NULLIF(COUNT(*),0) DESC
        """,
        nativeQuery = true
    )
    fun posPerformanceNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime
    ): List<Array<Any>> // [String pos, BigInteger total, BigInteger correct]

    // Response times (JPQL; aralıklı)
    @Query("""
      SELECT l.responseMs 
      FROM PracticeLog l
      WHERE l.userId = :userId 
        AND l.responseMs IS NOT NULL
        AND l.createdAt >= :from
        AND l.createdAt <  :to
      ORDER BY l.responseMs
    """)
    fun responseTimes(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime
    ): List<Int>
}