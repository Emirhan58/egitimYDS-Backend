package com.ingilizce.egitimYDS.exceptions

import org.springframework.http.HttpStatus

class CustomAuthException(message: String, val status: HttpStatus) : RuntimeException(message)