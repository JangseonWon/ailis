package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.response.AdminInfoResponse
import com.idrsys.ailis.base.application.dto.response.UserDetailsResponse

interface AdminQueryUseCase {
    suspend fun getAdminAuthInfo(username: String): UserDetailsResponse
    suspend fun getAdminInfo(adminId: String): AdminInfoResponse
}