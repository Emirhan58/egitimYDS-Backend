package com.ingilizce.egitimYDS.domain.dtos.user

import com.ingilizce.egitimYDS.domain.enums.Role

data class UserDto(
    val id: Long?,
    val username: String,
    val email: String,
    val firstName: String?,
    val lastName: String?,
    val bio: String?,
    val profileImage: String?,
    val role: Role,
    val isActive: Boolean
)