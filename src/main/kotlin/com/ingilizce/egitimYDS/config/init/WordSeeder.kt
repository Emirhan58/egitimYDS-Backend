package com.ingilizce.egitimYDS.config.init

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.ingilizce.egitimYDS.domain.entities.Word
import com.ingilizce.egitimYDS.repositories.WordRepository
import com.ingilizce.egitimYDS.services.UserWordStatsInitService
import org.springframework.boot.CommandLineRunner
import org.springframework.core.annotation.Order
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component

data class WordImportDto(
    val textEn: String,
    val difficulty: Int,
    val partOfSpeech: String? = null
)

@Component
@Order(2) // UserSeeder'dan sonra çalışsın
class WordSeeder(
    private val wordRepository: WordRepository,
    private val objectMapper: ObjectMapper,
    private val userWordStatsInitService: UserWordStatsInitService
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        if (wordRepository.count() == 0L) {
            println("📚 Starting word seeding...")

            try {
                val resource = ClassPathResource("words-import.json")
                val words: List<WordImportDto> = objectMapper.readValue(resource.inputStream)

                var inserted = 0
                var skipped = 0
                val newWordIds = mutableListOf<Long>()

                words.forEach { dto ->
                    try {
                        if (!wordRepository.existsByTextEnIgnoreCase(dto.textEn)) {
                            val word = Word(
                                textEn = dto.textEn,
                                difficulty = dto.difficulty.coerceIn(1, 10),
                                partOfSpeech = dto.partOfSpeech
                            )
                            val saved = wordRepository.save(word)
                            newWordIds.add(saved.id!!)
                            inserted++
                        } else {
                            skipped++
                        }
                    } catch (e: Exception) {
                        println("Warning: Error importing word '${dto.textEn}': ${e.message}")
                        skipped++
                    }
                }

                if (newWordIds.isNotEmpty()) {
                    userWordStatsInitService.initStatsForNewWords(newWordIds)
                }

                println("Word seeding completed!")
                println("   📥 Inserted: $inserted words")
                println("   ⏭️  Skipped: $skipped words")

            } catch (e: Exception) {
                println("❌ Error reading words-import.json: ${e.message}")
                e.printStackTrace()
            }

        } else {
            println("ℹ️ Words already seeded (${wordRepository.count()} words in database)")
        }
    }
}
