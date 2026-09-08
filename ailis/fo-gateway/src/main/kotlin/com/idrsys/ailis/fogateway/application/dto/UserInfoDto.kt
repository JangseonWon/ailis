package com.idrsys.ailis.fogateway.application.dto

data class UserInfoDto(
    val userId: String,
    val userName: String,
    val authorities: List<String> = emptyList()
)
