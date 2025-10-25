package com.ingilizce.egitimYDS.services

import com.ingilizce.egitimYDS.domain.dtos.user.UpdateUserRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UserCreateRequest
import com.ingilizce.egitimYDS.domain.entities.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserService {
    fun getAllUsers(search: String, pageable: Pageable): Page<User>
    fun getUserById(id: Long) : User
    fun getUserByEmail(email: String) : User
    fun createUser(request: UserCreateRequest): User
    fun updateUser(email: String, updateRequest: UpdateUserRequest): User
    fun deleteUserByEmail(email: String)
    fun updateUserByAdmin(id: Long, request: UpdateUserRequest): User
    fun createUserByAdmin(request: UserCreateRequest): User
    fun deleteUserById(id: Long)
}