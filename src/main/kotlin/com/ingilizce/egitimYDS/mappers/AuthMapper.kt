package com.ingilizce.egitimYDS.mappers

import com.ingilizce.egitimYDS.domain.dtos.auth.LoginResponse

object AuthMapper {
    fun toLoginDto(accessToken: String, refreshToken:String) = LoginResponse(
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}