package com.ingilizce.egitimYDS.services

interface ClamAVScanner {
    fun scan(fileBytes: ByteArray): Boolean
}