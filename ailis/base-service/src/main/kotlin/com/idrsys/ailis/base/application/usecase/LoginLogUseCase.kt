package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogCommand
import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogSearchParam
import com.idrsys.ailis.base.application.dto.response.LoginLogResponse
import com.idrsys.ailis.base.domain.model.LoginLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface LoginLogUseCase {
    suspend fun searchLoginLogs(searchParam: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse>
    suspend fun searchLoginLogsByUserId(userId: String, searchParam: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse>
    suspend fun registerLoginLog(command: LoginLogCommand): LoginLog
}
