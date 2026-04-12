package com.ingilizce.egitimYDS.services.impl

import com.ingilizce.egitimYDS.domain.dtos.user.UpdateUserRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UserCreateRequest
import com.ingilizce.egitimYDS.domain.entities.User
import com.ingilizce.egitimYDS.domain.enums.Role
import com.ingilizce.egitimYDS.repositories.UserRepository
// import com.ingilizce.egitimYDS.services.ClamAVScanner
import com.ingilizce.egitimYDS.services.FileStorageService
import com.ingilizce.egitimYDS.services.UserService
import com.ingilizce.egitimYDS.services.UserWordStatsInitService
import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserServiceImpl (
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    // private val clamAVScanner: ClamAVScanner,
    private val fileStorageService: FileStorageService,
    private val userWordStatsInitService: UserWordStatsInitService
) : UserService {
    override fun getAllUsers(search: String, pageable: Pageable): Page<User> {
        return if (search.isBlank()) {
            userRepository.findAll(pageable)
        } else {
            userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search, pageable)
        }
    }


    override fun getUserById(id: Long): User {
        val user: User = userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }
        return user
    }

    override fun getUserByEmail(email: String): User {
        val user: User = userRepository.findByEmail(email) ?: throw EntityNotFoundException("User not found with email: $email")
        return user
    }

    override fun createUser(request: UserCreateRequest): User {
        if (userRepository.findByEmail(request.email) != null) {
            throw IllegalArgumentException("Email already in use")
        }
        if (userRepository.findByUsername(request.username) != null) {
            throw IllegalArgumentException("Username already taken")
        }

        val user = User(
            username = request.username,
            email = request.email,
            password = passwordEncoder.encode(request.password),
            firstName = request.firstName,
            lastName = request.lastName,
            bio = request.bio,
            role = Role.USER
        )

        val savedUser = userRepository.save(user)
        userWordStatsInitService.initStatsForNewUser(savedUser.id!!)
        return savedUser
    }

    override fun updateUser(email: String, updateRequest: UpdateUserRequest): User {
        val user = userRepository.findByEmail(email)
            ?: throw EntityNotFoundException("User not found with email: $email")

        user.firstName = updateRequest.firstName
        user.lastName = updateRequest.lastName
        user.bio = updateRequest.bio
        val image = updateRequest.profileImage

        if (image != null && !image.isEmpty) {
            // clamAVScanner.scan(image.bytes)
            user.profileImage = fileStorageService.store(image)
        }

        return userRepository.save(user)
    }

    override fun deleteUserByEmail(email: String) {
        val user = userRepository.findByEmail(email)
            ?: throw EntityNotFoundException("User not found with email: $email")
        userRepository.delete(user)
    }

    override fun updateUserByAdmin(id: Long, request: UpdateUserRequest): User {
        val user = userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }

        request.firstName?.let { user.firstName = it }
        request.lastName?.let { user.lastName = it }
        request.bio?.let { user.bio = it }

        val image = request.profileImage

        if (image != null && !image.isEmpty) {
            // clamAVScanner.scan(image.bytes)
            user.profileImage = fileStorageService.store(image)
        }
        return userRepository.save(user)
    }

    override fun createUserByAdmin(request: UserCreateRequest): User {
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already in use")
        }
        if (userRepository.existsByUsername(request.username)) {
            throw IllegalArgumentException("Username already in use")
        }
        val profileImage = request.profileImage

        val user = User(
            email = request.email,
            username = request.username,
            password = passwordEncoder.encode(request.password),
            role = Role.USER,
            firstName = request.firstName,
            lastName = request.lastName,
            bio = request.bio
        )

        if (profileImage != null && !profileImage.isEmpty) {
            // clamAVScanner.scan(profileImage.bytes)
            user.profileImage = fileStorageService.store(profileImage)
        }

        val savedUser = userRepository.save(user)
        userWordStatsInitService.initStatsForNewUser(savedUser.id!!)
        return savedUser
    }

    override fun deleteUserById(id: Long) {
        val user = userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }

        userRepository.delete(user)
    }
}