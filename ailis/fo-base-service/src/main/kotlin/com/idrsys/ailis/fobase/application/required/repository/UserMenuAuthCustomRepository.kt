package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.fobase.application.dto.response.UserMenuAuthResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserMenuAuthCustomRepository {
    suspend fun countUserMenuAuthorizations(searchParam: UserMenuAuthSearchParam): Long
    suspend fun findUserMenuAuthorizations(searchParam: UserMenuAuthSearchParam, pageable: Pageable): Page<UserMenuAuthResponse>
}
