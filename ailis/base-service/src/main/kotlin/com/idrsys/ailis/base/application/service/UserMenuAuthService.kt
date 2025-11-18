package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.base.application.dto.response.UserMenuAuthResponse
import com.idrsys.ailis.base.application.required.repository.UserMenuAuthCustomRepository
import com.idrsys.ailis.base.application.usecase.UserMenuAuthUseCase
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserMenuAuthService(
    private val userMenuAuthRepository: UserMenuAuthCustomRepository,
) : UserMenuAuthUseCase {
    override suspend fun search(searchParam: UserMenuAuthSearchParam, pageable: Pageable): Page<UserMenuAuthResponse> {
        val total = userMenuAuthRepository.countUserMenuAuthorizations(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val userMenuAuthResponses = userMenuAuthRepository.findUserMenuAuthorizations(searchParam, pageable).toList()

        return PageImpl(userMenuAuthResponses, pageable, total)
    }
}