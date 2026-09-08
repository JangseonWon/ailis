package com.idrsys.security.dto

data class SnsOAuthProperty(
    val clientId: String,
    val clientSecret: String,
    val redirectUri: String,
    val grantType: String = "authorization_code",
)
