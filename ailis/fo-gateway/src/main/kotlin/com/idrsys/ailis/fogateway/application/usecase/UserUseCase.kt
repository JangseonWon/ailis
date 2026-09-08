package com.idrsys.ailis.fogateway.application.usecase

import com.idrsys.ailis.fogateway.application.dto.UserInfoDto

interface UserUseCase {
    suspend fun getUserInfo(userId: String): UserInfoDto
}
