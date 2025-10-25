package com.ingilizce.egitimYDS.controllers

import com.ingilizce.egitimYDS.domain.dtos.auth.ResetPasswordRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UpdateUserRequest
import com.ingilizce.egitimYDS.domain.dtos.user.UserDto
import com.ingilizce.egitimYDS.domain.entities.User
import com.ingilizce.egitimYDS.mappers.UserMapper
import com.ingilizce.egitimYDS.security.BlogUserDetails
import com.ingilizce.egitimYDS.services.AuthenticationService
import com.ingilizce.egitimYDS.services.UserService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("api/v1/users")
@Tag(name = "User", description = "User Operations")
class UserController (
    private val userService: UserService,
    private val authenticationService: AuthenticationService
) {
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    fun getCurrentUser(
        @AuthenticationPrincipal userDetails: BlogUserDetails
    ): ResponseEntity<UserDto> {
        val user: User = userService.getUserByEmail(userDetails.username)
        val userDto: UserDto = UserMapper.toDto(user)
        return ResponseEntity.ok(userDto)
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun updateCurrentUser(
        @AuthenticationPrincipal userDetails: BlogUserDetails,
        @ModelAttribute request: UpdateUserRequest
    ): ResponseEntity<UserDto> {
        val updatedUser: User = userService.updateUser(userDetails.username, request)
        val updatedUserDto: UserDto = UserMapper.toDto(updatedUser)
        return ResponseEntity.ok(updatedUserDto)
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping
    fun deleteCurrentUser(
        @AuthenticationPrincipal userDetails: BlogUserDetails
    ): ResponseEntity<Void> {
        userService.deleteUserByEmail(userDetails.username)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/create-password")
    fun resetPassword(@RequestBody request: ResetPasswordRequest): ResponseEntity<String> {
        authenticationService.resetPassword(request.token, request.newPassword)
        return ResponseEntity.ok("Password updated successfully.")
    }
}