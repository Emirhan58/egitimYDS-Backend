package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.services.FileStorageService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.util.UUID

@Service
class FileStorageServiceImpl(
    @Value("\${app.upload-dir}") private val uploadDir: String
) : FileStorageService {

    private val uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize()

    override fun store(file: MultipartFile): String {
        val cleanName = file.originalFilename?.substringAfterLast('/')?.substringAfterLast('\\') ?: "file"
        val fileName = "${UUID.randomUUID()}_$cleanName"
        val filePath = uploadPath.resolve(fileName)
        Files.createDirectories(uploadPath)
        Files.write(filePath, file.bytes)
        return fileName
    }

    override fun delete(fileName: String) {
        val filePath = uploadPath.resolve(fileName)
        if (Files.exists(filePath)) Files.delete(filePath)
    }
}