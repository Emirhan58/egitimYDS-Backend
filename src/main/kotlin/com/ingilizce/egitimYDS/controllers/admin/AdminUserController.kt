package com.ingilizce.egitimYDS.controllers.admin

import com.ingilizce.egitimYDS.domain.dtos.user.UpdateUserRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UserCreateRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UserDto
import com.ingilizce.egitimYDS.domain.entities.User
import com.ingilizce.egitimYDS.mappers.UserMapper
import com.ingilizce.egitimYDS.services.UserService
import jakarta.validation.Valid
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Admin User", description = "Admin User Operations")
class AdminUserController (
    private val userService: UserService
){

    @GetMapping
    fun listUsers(
        @RequestParam(defaultValue = "") search: String,
        @PageableDefault(size = 10, sort = ["username"], direction = Sort.Direction.ASC)
        @ParameterObject pageable: Pageable
    ): ResponseEntity<Page<UserDto>> {
        val users: Page<User> = userService.getAllUsers(search, pageable)
        val usersDto: Page<UserDto> = users.map(UserMapper::toDto)
        return ResponseEntity.ok(usersDto)
    }


    @GetMapping("/{id}")
    fun getUser(
        @PathVariable id: Long,
    ): ResponseEntity<UserDto>
    {
        val user: User = userService.getUserById(id)
        val userDto: UserDto = UserMapper.toDto(user)
        return ResponseEntity.ok(userDto)
    }

    @PutMapping("/{id}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun updateUser(
        @PathVariable id: Long,
        @Valid @ModelAttribute request: UpdateUserRequest
    ): ResponseEntity<UserDto> {
        val updatedUser: User = userService.updateUserByAdmin(id, request)
        val updatedUserDto: UserDto = UserMapper.toDto(updatedUser)
        return ResponseEntity.ok(updatedUserDto)
    }

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createUser(
        @Valid @ModelAttribute request: UserCreateRequest
    ): ResponseEntity<UserDto> {
        val savedUser: User = userService.createUserByAdmin(request)
        val savedUserDto: UserDto = UserMapper.toDto(savedUser)
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUserDto)
    }

    @DeleteMapping("/{id}")
    fun deleteUserById(
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        userService.deleteUserById(id)
        return ResponseEntity.noContent().build()
    }
}