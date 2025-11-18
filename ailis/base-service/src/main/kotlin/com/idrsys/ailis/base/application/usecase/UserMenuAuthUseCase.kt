package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.base.application.dto.response.UserMenuAuthResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserMenuAuthUseCase {
    suspend fun search(searchParam: UserMenuAuthSearchParam, pageable: Pageable): Page<UserMenuAuthResponse>
}
