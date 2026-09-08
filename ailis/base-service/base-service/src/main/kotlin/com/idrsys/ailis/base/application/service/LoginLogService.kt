package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogCommand
import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogSearchParam
import com.idrsys.ailis.base.application.dto.response.LoginLogResponse
import com.idrsys.ailis.base.application.required.repository.LoginLogCustomRepository
import com.idrsys.ailis.base.application.usecase.LoginLogUseCase
import com.idrsys.ailis.base.domain.model.LoginLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class LoginLogService(
    private val loginLogRepository: LoginLogCustomRepository,
    private val userService: UserService
) : LoginLogUseCase {

    @Transactional(readOnly = true)
    override suspend fun searchLoginLogs(searchParam: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse> {
        return loginLogRepository.findBySearchParam(searchParam, pageable)
    }

    @Transactional(readOnly = true)
    override suspend fun searchLoginLogsByUserId(userId: String, searchParam: LoginLogSearchParam, pageable: Pageable): Page<LoginLogResponse> {
        return loginLogRepository.findAllByUserId(userId, searchParam, pageable)
    }

    override suspend fun registerLoginLog(command: LoginLogCommand): LoginLog {
        return loginLogRepository.save(
            LoginLog(
                userId = command.adminId,
                deptNm = null,
                userNm = null,
                accessIpAddr = command.accessIp,
                macAddr = null,
                loginDtime = command.loginDtime,
                logoutDtime = null,
                creator = command.adminId,
                createDtime = LocalDateTime.now(),
                updater = command.adminId,
                updateDtime = LocalDateTime.now()
            )
        ).apply {
            userService.clearLoginFailNum(command.adminId)
        }
    }
}
