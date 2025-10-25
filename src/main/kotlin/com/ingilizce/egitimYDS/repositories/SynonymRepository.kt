package com.ingilizce.egitimYDS.repositories

import com.ingilizce.egitimYDS.domain.entities.Synonym
import com.ingilizce.egitimYDS.domain.enums.SynonymType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param


interface SynonymRepository : JpaRepository<Synonym, Long> {

    fun existsByWordIdAndSynonymWordIdAndType(wordId: Long, synonymWordId: Long, type: SynonymType): Boolean

    @EntityGraph(attributePaths = ["word", "synonymWord"])
    @Query(
        """
        SELECT s FROM Synonym s
        WHERE (:wordId IS NULL OR s.word.id = :wordId)
          AND (:type IS NULL OR s.type = :type)
          AND (
              :pattern IS NULL
              OR LOWER(s.word.textEn) LIKE :pattern
              OR LOWER(s.synonymWord.textEn) LIKE :pattern
          )
        """
    )
    fun search(
        @Param("wordId") wordId: Long?,
        @Param("type") type: SynonymType?,
        @Param("pattern") pattern: String?,
        pageable: Pageable
    ): Page<Synonym>
}