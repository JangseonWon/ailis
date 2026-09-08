package com.idrsys.ailis.fosales.application.service

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserAuthInfoResponse
import com.idrsys.ailis.fosales.application.required.repository.HpLoginUserInnerRepository
import org.springframework.stereotype.Service

@Service
class HpLoginUserInnerService(
    private val hpLoginUserInnerRepository: HpLoginUserInnerRepository
) {

    suspend fun getAuthInfo(username: String): HpLoginUserAuthInfoResponse? {
        return hpLoginUserInnerRepository.findAuthInfoByUsername(username)
    }
}
