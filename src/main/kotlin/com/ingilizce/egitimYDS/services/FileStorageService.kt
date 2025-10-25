package com.ingilizce.egitimYDS.services

import org.springframework.web.multipart.MultipartFile

interface FileStorageService {
    fun store(file: MultipartFile): String
    fun delete(fileName: String)
}