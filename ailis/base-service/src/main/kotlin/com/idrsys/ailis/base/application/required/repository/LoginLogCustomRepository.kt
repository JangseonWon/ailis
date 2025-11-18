package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogSearchParam
import com.idrsys.ailis.base.application.dto.response.LoginLogResponse
import com.idrsys.ailis.base.domain.model.LoginLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface LoginLogCustomRepository {

    suspend fun save(loginLog: LoginLog): LoginLog

    suspend fun findById(loginLogId: Long): LoginLog?

    suspend fun findBySearchParam(param: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse>

    suspend fun findAllByUserId(userId: String, param: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse>
}
