package com.idrsys.ailis.bogateway.application.usecase

import com.idrsys.ailis.bogateway.application.dto.response.AdminInfoDto

interface AdminUseCase {
    suspend fun getAdminInfo(adminId: String): AdminInfoDto
}
