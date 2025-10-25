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

    @Query(
        value = """
            SELECT (l.created_at::date) AS d, COUNT(*) AS cnt
            FROM practice_logs l
            WHERE l.user_id = :userId
              AND l.created_at >= :from
            GROUP BY l.created_at::date
            ORDER BY d
        """,
        nativeQuery = true
    )
    fun countPerDayNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime
    ): List<Array<Any>>  // [Date, BigInteger]

    // Heatmap (dow & hour): native
    @Query(
        value = """
            SELECT EXTRACT(DOW  FROM l.created_at) AS dow,
                   EXTRACT(HOUR FROM l.created_at) AS h,
                   COUNT(*) AS cnt
            FROM practice_logs l
            WHERE l.user_id = :userId
              AND l.created_at >= :from
            GROUP BY EXTRACT(DOW  FROM l.created_at),
                     EXTRACT(HOUR FROM l.created_at)
            ORDER BY 1, 2
        """,
        nativeQuery = true
    )
    fun heatmapNative(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime
    ): List<Array<Any>> // [Double, Double, BigInteger]

    // Response times: JPQL
    @Query("""
      SELECT l.responseMs 
      FROM PracticeLog l
      WHERE l.userId = :userId 
        AND l.responseMs IS NOT NULL
        AND l.createdAt >= :from
      ORDER BY l.responseMs
    """)
    fun responseTimes(
        @Param("userId") userId: Long,
        @Param("from") from: LocalDateTime
    ): List<Int>
}