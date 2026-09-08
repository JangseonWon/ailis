package com.idrsys.ailis.bogateway.application.required.dto

import com.idrsys.ailis.bogateway.application.dto.response.AdminInfoDto

interface AdminGetter {
    suspend fun getAdminInfo(adminId: String): AdminInfoDto
}
