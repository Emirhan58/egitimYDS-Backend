package com.ingilizce.egitimYDS.config.init

import com.ingilizce.egitimYDS.domain.entities.User
import com.ingilizce.egitimYDS.repositories.UserRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class UserSeeder(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        if (userRepository.count() == 0L) {
            val user = User(username = "admin", email = "admin@dev.com", password = passwordEncoder.encode("1234"))
            userRepository.save(user)
            println("📦 Seed user created!")
        } else {
            println("ℹ️ Seed user already created.")
        }
    }
}