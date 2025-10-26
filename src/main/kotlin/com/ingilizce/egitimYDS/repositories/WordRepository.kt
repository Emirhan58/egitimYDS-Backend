package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.Word
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface WordRepository : JpaRepository<Word, Long> {

    fun findByTextEnIgnoreCase(textEn: String): Word?

    fun existsByTextEnIgnoreCase(textEn: String): Boolean

    fun findByTextEnContainingIgnoreCaseOrPartOfSpeechContainingIgnoreCase(
        textEn: String, partOfSpeech: String, pageable: Pageable
    ): Page<Word>

    @Query(
        """
    SELECT w FROM Word w
    WHERE (:pos IS NULL OR LOWER(w.partOfSpeech) = :pos)
      AND (:pattern IS NULL OR LOWER(w.textEn) LIKE :pattern)
    """
    )
    fun searchByTextEnAndPos(
        @Param("pattern") pattern: String?,   // ör: "%run%"
        @Param("pos") pos: String?,
        pageable: Pageable
    ): Page<Word>
}