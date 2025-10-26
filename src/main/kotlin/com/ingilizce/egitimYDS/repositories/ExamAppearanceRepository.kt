package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.ExamAppearance
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ExamAppearanceRepository : JpaRepository<ExamAppearance, Long> {

    @EntityGraph(attributePaths = ["word"])
    @Query(
        """
        SELECT e FROM ExamAppearance e
        WHERE 
          (:wordId IS NULL OR e.word.id = :wordId)
          AND (:year IS NULL OR e.examYear = :year)
          AND (:examLower IS NULL OR LOWER(e.examName) = :examLower)
          AND (:posLower IS NULL OR LOWER(e.word.partOfSpeech) = :posLower)
          AND (
                :pattern IS NULL
             OR LOWER(e.examName)      LIKE :pattern
             OR LOWER(e.examPart)      LIKE :pattern
             OR LOWER(e.reference)     LIKE :pattern
             OR LOWER(e.word.textEn)   LIKE :pattern
          )
        """
    )
    fun search(
        @Param("wordId") wordId: Long?,
        @Param("year") year: Int?,
        @Param("examLower") examLower: String?,   // ex: "yds"
        @Param("posLower") posLower: String?,     // ex: "verb"
        @Param("pattern") pattern: String?,       // ex: "%reading%"
        pageable: Pageable
    ): Page<ExamAppearance>

    fun findByWordId(wordId: Long): List<ExamAppearance>
    fun existsByWordIdAndExamNameIgnoreCaseAndExamYearAndExamPartIgnoreCase(
        wordId: Long,
        examName: String,
        examYear: Int?,
        examPart: String?
    ): Boolean
}
