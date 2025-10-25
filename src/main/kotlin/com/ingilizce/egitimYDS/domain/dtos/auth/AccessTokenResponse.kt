package com.ingilizce.egitimYDS.domain.dtos.auth

data class AccessTokenResponse(
    val accessToken: String,
    val expiresIn: Long
)