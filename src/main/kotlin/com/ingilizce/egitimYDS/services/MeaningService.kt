package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.meaning.MeaningUpdateRequest
import com.ingilizce.egitimYDS.domain.entities.MeaningTr
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface MeaningService {
    fun create(req: MeaningCreateRequest): MeaningTr
    fun get(id: Long): MeaningTr
    fun search(search: String, pos: String?, pageable: Pageable): Page<MeaningTr>
    fun update(id: Long, req: MeaningUpdateRequest): MeaningTr
    fun delete(id: Long)
}