package com.idrsys.ailis.fogateway.application.service

import com.idrsys.ailis.fogateway.application.dto.UserInfoDto
import com.idrsys.ailis.fogateway.application.usecase.UserUseCase
import org.springframework.stereotype.Service

@Service
class UserService : UserUseCase {
    override suspend fun getUserInfo(userId: String): UserInfoDto {
        return UserInfoDto(userId = userId, userName = userId)
    }
}
