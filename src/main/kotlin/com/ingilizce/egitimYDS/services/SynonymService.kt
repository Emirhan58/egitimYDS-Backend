package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.synonym.SynonymUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.Synonym
import com.ingilizce.egitimYDS.domain.enums.SynonymType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SynonymService {
    fun create(req: SynonymCreateRequest): Synonym
    fun get(id: Long): Synonym
    fun search(search: String, wordId: Long?, type: SynonymType?, pageable: Pageable): Page<Synonym>
    fun update(id: Long, req: SynonymUpdateRequest): Synonym
    fun delete(id: Long)
}