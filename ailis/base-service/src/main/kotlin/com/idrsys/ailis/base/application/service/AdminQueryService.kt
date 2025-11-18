package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.response.AdminInfoResponse
import com.idrsys.ailis.base.application.dto.response.UserDetailsResponse
import com.idrsys.ailis.base.application.usecase.AdminQueryUseCase
import com.idrsys.ailis.base.application.required.repository.RoleAuthMappingCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.domain.enums.UserStatEnum
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AdminQueryService(
    private val userRepository: UserCustomRepository,
    private val roleAuthMappingRepository: RoleAuthMappingCustomRepository
) : AdminQueryUseCase {

    @Transactional(readOnly = true)
    override suspend fun getAdminAuthInfo(username: String): UserDetailsResponse {
        val user = userRepository.findById(username)
            ?: throw RuntimeException("User not found: $username")


        val roleCodes = listOf<String>(user.basicRoleCd) + (user.addRoleLst?.split(",") ?: emptyList<String>())
        val authorities = roleAuthMappingRepository.findByRoleCdIn(roleCodes)
            .map { it.authCdLst?.split(",") ?: emptyList<String>() }
            .flatten()
            .distinct()

        return UserDetailsResponse(
            adminId = user.userId,
            email = user.emailAddr,
            passwd = user.pswd ?: "",
            userStat = user.userStat,
            loginFailNum = user.loginFailNum,
            loginPossYn = user.loginPossYn,
            roleCodes = roleCodes,
            authorities = authorities,
            enabled = user.useYn
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getAdminInfo(adminId: String): AdminInfoResponse {
        val user = userRepository.findById(adminId)
            ?: throw RuntimeException("Admin not found: $adminId")

        val authorities = mutableListOf<String>()
        user.basicRoleCd.let { authorities.add(it) }
        user.addRoleLst?.let { additionalRoles ->
            authorities.addAll(additionalRoles.split(",").map { it.trim() })
        }

        return AdminInfoResponse(
            adminId = user.userId,
            adminName = user.userNm,
            email = user.emailAddr,
            deptCd = user.deptCd, // TODO: 부서명을 가져오기 위해서는 Department 조인 필요
            deptNm = ""
        )
    }
}
