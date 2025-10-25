package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.exceptions.VirusDetectedException
import com.ingilizce.egitimYDS.services.ClamAVScanner
import org.springframework.stereotype.Service
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket

@Service
class ClamAVScannerImpl : ClamAVScanner {
    private val clamAVHost = "localhost"
    private val clamAVPort = 3310

    override fun scan(fileBytes: ByteArray): Boolean {
        Socket(clamAVHost, clamAVPort).use { socket ->
            val outputStream: OutputStream = socket.getOutputStream()
            val inputStream: InputStream = socket.getInputStream()

            // Send zINSTREAM command
            outputStream.write(("zINSTREAM" + '\u0000').toByteArray())


            var offset = 0
            val chunkSize = 2048
            while (offset < fileBytes.size) {
                val length = minOf(chunkSize, fileBytes.size - offset)
                val chunk = fileBytes.copyOfRange(offset, offset + length)

                outputStream.write(intToByteArray(length)) // send size
                outputStream.write(chunk) // send chunk
                offset += length
            }

            // Send zero-length to end stream
            outputStream.write(intToByteArray(0))
            outputStream.flush()

            // Read response
            val response = inputStream.bufferedReader().readLine()

            if(!response.contains("OK")) throw VirusDetectedException("Virus has been detected.")
            return true
        }
    }

    private fun intToByteArray(value: Int): ByteArray {
        return byteArrayOf(
            ((value shr 24) and 0xFF).toByte(),
            ((value shr 16) and 0xFF).toByte(),
            ((value shr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )
    }
}