package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface MeaningRepository : JpaRepository<MeaningTr, Long> {

    @Query(
        """
    SELECT m FROM MeaningTr m
    WHERE 
      (:posLower IS NULL OR LOWER(m.word.partOfSpeech) = :posLower)
      AND (
        :pattern IS NULL 
        OR LOWER(m.meaningTr) LIKE :pattern
        OR LOWER(m.word.textEn) LIKE :pattern
      )
    """
    )
    fun search(
        @Param("pattern") pattern: String?,
        @Param("posLower") posLower: String?,
        pageable: Pageable
    ): Page<MeaningTr>

    fun findByWordId(wordId: Long): List<MeaningTr>
    fun existsByWordIdAndMeaningTrIgnoreCase(wordId: Long, meaningTr: String): Boolean
}