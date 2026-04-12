package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.entities.UserWordStat
import com.ingilizce.egitimYDS.repositories.UserRepository
import com.ingilizce.egitimYDS.repositories.UserWordStatRepository
import com.ingilizce.egitimYDS.repositories.WordRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UserWordStatsInitService(
    private val userRepository: UserRepository,
    private val wordRepository: WordRepository,
    private val statRepository: UserWordStatRepository
) {

    /**
     * Yeni kullanıcı register olduğunda: tüm mevcut kelimeler için stat oluştur.
     */
    @Transactional
    fun initStatsForNewUser(userId: Long) {
        val existingWordIds = statRepository.findAllByUserId(userId)
            .map { it.word.id!! }
            .toSet()

        val words = wordRepository.findAll()
            .filter { it.id!! !in existingWordIds }

        val stats = words.map { word ->
            UserWordStat(
                userId = userId,
                word = word,
                correctCount = 0,
                wrongCount = 0,
                easiness = 2.5,
                intervalDays = 0,
                repetitions = 0,
                nextReviewAt = LocalDateTime.now(),
                lastPracticed = null
            )
        }

        if (stats.isNotEmpty()) {
            statRepository.saveAll(stats)
        }
    }

    /**
     * Yeni kelime(ler) eklendiğinde: tüm aktif kullanıcılar için stat oluştur.
     */
    @Transactional
    fun initStatsForNewWords(wordIds: List<Long>) {
        if (wordIds.isEmpty()) return

        val users = userRepository.findAll()
        val words = wordRepository.findAllById(wordIds)

        val now = LocalDateTime.now()
        val stats = mutableListOf<UserWordStat>()

        for (user in users) {
            val existingWordIds = statRepository.findAllByUserId(user.id!!)
                .map { it.word.id!! }
                .toSet()

            for (word in words) {
                if (word.id!! !in existingWordIds) {
                    stats += UserWordStat(
                        userId = user.id!!,
                        word = word,
                        correctCount = 0,
                        wrongCount = 0,
                        easiness = 2.5,
                        intervalDays = 0,
                        repetitions = 0,
                        nextReviewAt = now,
                        lastPracticed = null
                    )
                }
            }
        }

        if (stats.isNotEmpty()) {
            statRepository.saveAll(stats)
        }
    }
}
