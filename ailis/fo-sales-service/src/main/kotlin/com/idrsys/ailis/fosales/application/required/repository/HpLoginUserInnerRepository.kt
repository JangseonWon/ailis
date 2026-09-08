package com.idrsys.ailis.fosales.application.required.repository

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserAuthInfoResponse

interface HpLoginUserInnerRepository {
    suspend fun findAuthInfoByUsername(username: String): HpLoginUserAuthInfoResponse?
}
