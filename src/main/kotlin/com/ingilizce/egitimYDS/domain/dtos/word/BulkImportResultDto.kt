package com.ingilizce.egitimYDS.domain.dtos.word

data class BulkImportResultDto(
    val total: Int,
    val inserted: Int,
    val skipped: Int,
    val errors: List<RowErrorDto>,
    val items: List<WordDto>        // başarıyla eklenenler
)