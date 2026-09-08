package com.idrsys.ailis.fosales.application.service

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserResponse
import com.idrsys.ailis.fosales.application.dto.request.HpLoginUserCommand
import com.idrsys.ailis.fosales.application.required.repository.HpLoginUserRepository
import com.idrsys.ailis.fosales.domain.model.HpLoginUser
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Service
class HpLoginUserService(
    private val hpLoginUserRepository: HpLoginUserRepository,
    private val passwordEncoder: PasswordEncoder,
) {

    suspend fun getHpLoginUserPage(
        custCd: String,
        loginNm: String?,
        loginId: String?,
        useYn: Boolean?,
        pageable: Pageable,
    ): Page<HpLoginUserResponse> {
        val custMstId = hpLoginUserRepository.findCustMstIdByCustCd(custCd)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "고객 정보를 찾을 수 없습니다.")
        val content = hpLoginUserRepository.findHpLoginUsers(custMstId, loginNm, loginId, useYn, pageable)
        val total = hpLoginUserRepository.countHpLoginUsers(custMstId, loginNm, loginId, useYn)
        return PageImpl(content, pageable, total)
    }

    suspend fun createHpLoginUser(custCd: String, command: HpLoginUserCommand, creator: String): HpLoginUserResponse {
        val custMstId = hpLoginUserRepository.findCustMstIdByCustCd(custCd)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "고객 정보를 찾을 수 없습니다.")

        val encodedPswd = command.loginPswd?.takeIf { it.isNotBlank() }
            ?.let { passwordEncoder.encode(it) }
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호는 필수입니다.")

        val now = LocalDateTime.now()
        val hpLoginUser = HpLoginUser(
            hpLoginUserId = java.util.UUID.randomUUID().toString(),
            custMstId = custMstId,
            custCd = custCd,
            hpCustDiv = command.hpCustDiv,
            loginId = command.loginId,
            loginPswd = encodedPswd,
            loginNm = command.loginNm,
            loginPersonContact = command.loginPersonContact,
            useYn = true,
            creator = creator,
            createDtime = now,
            updater = creator,
            updateDtime = now,
        ).also { it.setAsNew() }

        val saved = hpLoginUserRepository.save(hpLoginUser)
        return saved.toResponse()
    }

    suspend fun updateHpLoginUser(hpLoginUserId: String, command: HpLoginUserCommand, updater: String): HpLoginUserResponse {
        val hpLoginUser = hpLoginUserRepository.findById(hpLoginUserId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.")

        val encodedPswd = command.loginPswd?.takeIf { it.isNotBlank() }?.let { passwordEncoder.encode(it) }
        hpLoginUser.update(
            encodedPswd = encodedPswd,
            loginNm = command.loginNm,
            hpCustDiv = command.hpCustDiv,
            loginPersonContact = command.loginPersonContact,
            useYn = command.useYn,
            updater = updater,
        )

        val saved = hpLoginUserRepository.save(hpLoginUser)
        return saved.toResponse()
    }

    suspend fun deleteHpLoginUser(hpLoginUserId: String) {
        hpLoginUserRepository.findById(hpLoginUserId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.")
        hpLoginUserRepository.deleteById(hpLoginUserId)
    }

    private fun HpLoginUser.toResponse() = HpLoginUserResponse(
        hpLoginUserId = hpLoginUserId!!,
        custMstId = custMstId,
        custCd = custCd,
        hpCustDiv = hpCustDiv,
        loginId = loginId,
        loginNm = loginNm,
        loginPersonContact = loginPersonContact,
        useYn = useYn,
        creator = creator,
        createDtime = createDtime,
        updater = updater,
        updateDtime = updateDtime,
    )
}
