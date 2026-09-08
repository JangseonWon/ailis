package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.response.AdminInfoResponse
import com.idrsys.ailis.base.application.dto.response.UserDetailsResponse
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.application.usecase.AdminQueryUseCase
import com.idrsys.ailis.base.application.required.repository.RoleAuthMappingCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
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
        val (user, department) = userRepository.findUserWithDeptById(adminId) ?: throw RuntimeException("Admin not found: $adminId")

        val roles = mutableListOf<String>()
        user.basicRoleCd.let { roles.add(it) }
        user.addRoleLst?.let { additionalRoles ->
            roles.addAll(additionalRoles.split(",").map { it.trim() }.filter { it.isNotBlank() })
        }

        return AdminInfoResponse(
            adminId = user.userId,
            adminName = user.userNm,
            email = user.emailAddr,
            deptCd = user.deptCd,
            deptNm = department?.let { department.deptNm } ?: "",
            roleCodes = roles
        )
    }
}
