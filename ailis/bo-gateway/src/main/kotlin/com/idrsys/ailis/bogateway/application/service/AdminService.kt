package com.idrsys.ailis.bogateway.application.service

import com.idrsys.ailis.bogateway.application.dto.response.AdminInfoDto
import com.idrsys.ailis.bogateway.application.required.dto.AdminGetter
import com.idrsys.ailis.bogateway.application.usecase.AdminUseCase
import org.springframework.stereotype.Service

@Service
class AdminService(private val adminGetter: AdminGetter) : AdminUseCase {
    override suspend fun getAdminInfo(adminId: String): AdminInfoDto = adminGetter.getAdminInfo(adminId)
}
