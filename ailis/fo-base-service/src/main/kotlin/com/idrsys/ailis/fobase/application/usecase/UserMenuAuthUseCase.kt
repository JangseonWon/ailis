package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.fobase.application.dto.response.UserMenuAuthResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserMenuAuthUseCase {
    suspend fun search(searchParam: UserMenuAuthSearchParam, pageable: Pageable): Page<UserMenuAuthResponse>
}
