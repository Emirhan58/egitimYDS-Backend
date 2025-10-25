package com.ingilizce.egitimYDS.domain.dtos.user

import org.springframework.web.multipart.MultipartFile

data class UpdateUserRequest(
    var firstName: String?,
    var lastName: String?,
    var bio: String?,
    var profileImage: MultipartFile? = null
)