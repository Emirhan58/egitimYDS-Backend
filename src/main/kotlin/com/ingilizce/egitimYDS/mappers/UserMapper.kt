package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.user.UserDto
import com.ingilizce.egitimYDS.domain.entities.User

object UserMapper {

    fun toDto(user: User): UserDto {
        return UserDto(
            id = user.id,
            username = user.username,
            email = user.email,
            firstName = user.firstName,
            lastName = user.lastName,
            bio = user.bio,
            profileImage = user.profileImage,
            role = user.role,
            isActive = user.isActive
        )
    }

    fun toDtoList(users: List<User>): List<UserDto> {
        return users.map { toDto(it) }
    }
}