package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.base.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.base.application.dto.response.DeptTypeResponse
import com.idrsys.ailis.base.application.dto.response.UserAutoCompleteResponse
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.base.application.dto.response.UserNameResponse
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.application.usecase.UserUseCase
import com.idrsys.ailis.base.domain.model.User
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.DepartmentMapper
import com.idrsys.ailis.base.shared.mapper.UserMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class UserService(
    private val userRepository: UserCustomRepository,
    private val passwordEncoder: PasswordEncoder,
    private val userMapper: UserMapper,
    private val departmentMapper: DepartmentMapper,
    private val departmentRepository: DepartmentCustomRepository,
    private val sysCodeRepository: SysCodeCustomRepository
) : UserUseCase {
    @Transactional(readOnly = true)
    override suspend fun getUsers(): Flow<UserResponse> {
        return userRepository.findAll().map(userMapper::toResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun getUser(id: String): UserResponse {
        val (user, dept) = userRepository.findUserWithDeptById(id)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $id")

        val deptResponse = dept?.let(departmentMapper::toDetailResponse)
        return userMapper.toResponse(user).copy(dept = deptResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun getUsersByIds(userIds: List<String>): List<UserResponse> {
        return userRepository.findAllWithDeptByIdIn(userIds)
            .map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }
            .toList()
    }

    @Transactional(readOnly = true)
    override suspend fun getUsersWithDept(searchParam: UserSearchParam): Flow<UserResponse> {
        // 1. Fetch users with departments
        val userDeptPairs = userRepository.findUsersWithDept(searchParam, Pageable.unpaged())
            .toList()

        // 2. Collect unique dept codes
        val deptCds = userDeptPairs.mapNotNull { (_, dept) -> dept?.deptCd }.distinct()

        // 3. Batch fetch dept types
        val deptTypesByDeptCd = if (deptCds.isNotEmpty()) {
            departmentRepository.findDeptTypesByDeptCds(deptCds)
        } else {
            emptyMap()
        }

        // 4. Batch fetch system codes for dept type names
        val deptTypeSystemCodes = if (deptTypesByDeptCd.isNotEmpty()) {
            sysCodeRepository.findByCateCds(listOf("DT"))
                .associate { it.cd to it.cdNm }
        } else {
            emptyMap()
        }

        // 5. Enrich responses with dept types
        return flow {
            userDeptPairs.forEach { (user, dept) ->
                val deptResponse = dept?.let { department ->
                    val deptTypes = deptTypesByDeptCd[department.deptCd]?.map { code ->
                        DeptTypeResponse(
                            deptTypeCd = code,
                            deptTypeNm = deptTypeSystemCodes[code] ?: code
                        )
                    } ?: emptyList()

                    departmentMapper.toDetailResponse(department).copy(deptTypes = deptTypes)
                }
                emit(userMapper.toResponse(user).copy(dept = deptResponse))
            }
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getUserPage(searchParam: UserSearchParam, pageable: Pageable): Page<UserResponse> {
        val total = userRepository.countUsers(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 1. Fetch users with departments
        val userDeptPairs = userRepository.findUsersWithDept(searchParam, pageable)
            .toList()

        // 2. Collect unique dept codes
        val deptCds = userDeptPairs.mapNotNull { (_, dept) -> dept?.deptCd }.distinct()

        // 3. Batch fetch dept types
        val deptTypesByDeptCd = if (deptCds.isNotEmpty()) {
            departmentRepository.findDeptTypesByDeptCds(deptCds)
        } else {
            emptyMap()
        }

        // 4. Batch fetch system codes for dept type names
        val deptTypeSystemCodes = if (deptTypesByDeptCd.isNotEmpty()) {
            sysCodeRepository.findByCateCds(listOf("DT"))
                .associate { it.cd to it.cdNm }
        } else {
            emptyMap()
        }

        // 5. Enrich responses with dept types
        val users = userDeptPairs.map { (user, dept) ->
            val deptResponse = dept?.let { department ->
                val deptTypes = deptTypesByDeptCd[department.deptCd]?.map { code ->
                    DeptTypeResponse(
                        deptTypeCd = code,
                        deptTypeNm = deptTypeSystemCodes[code] ?: code
                    )
                } ?: emptyList()

                departmentMapper.toDetailResponse(department).copy(deptTypes = deptTypes)
            }
            userMapper.toResponse(user).copy(dept = deptResponse)
        }

        return PageImpl(users, pageable, total)
    }

    override suspend fun registerUser(command: UserRegisterCommand, creator: String): UserResponse {
        if (userRepository.existsById(command.userId)) {
            throw IllegalArgumentException("이미 존재하는 사용자 ID입니다: ${command.userId}")
        }
        val now = LocalDateTime.now()
        val encoded = passwordEncoder.encode(command.pswd)
        val newUser = userMapper.toDomain(command, creator, now, encoded).apply { setNew() }
        val regiUser = userRepository.save(newUser)

        return userMapper.toResponse(regiUser)
    }

    override suspend fun updateUser(userId: String, command: UserUpdateCommand, updater: String): UserResponse {
        val user = userRepository.findById(userId)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $userId")

        val now = LocalDateTime.now()
        user.update(command)
        if (!command.pswd.isNullOrBlank()) {
            val encoded = passwordEncoder.encode(command.pswd)
            user.resetPassword(encoded, now)
        }
        user.auditUpdate(updater, now)

        val updateUser = userRepository.save(user)
        return userMapper.toResponse(updateUser)
    }
    //dead code , 추후 정리 예정
    override suspend fun resetPassword(userId: String, updater: String) {
        val user = userRepository.findById(userId)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $userId")

        val now = LocalDateTime.now()
        val encoded = passwordEncoder.encode("test1234")

        user.resetPassword(encoded, now)
        user.auditUpdate(updater, now)

        userRepository.save(user)
    }

    override suspend fun incrementLoginFailNum(adminId: String): User =
        userRepository.findById(adminId)?.apply {
            this.incrementLoginFailNum()
            userRepository.save(this)
        } ?: throw IllegalArgumentException("존재하지 않는 사용자 ID입니다: $adminId")

    override suspend fun clearLoginFailNum(adminId: String): User =
        userRepository.findById(adminId)?.apply {
            this.clearLoginFailNum()
            userRepository.save(this)
        } ?: throw IllegalArgumentException("존재하지 않는 사용자 ID입니다: $adminId")

    @Transactional(readOnly = true)
    override fun getUserAutoCompleteList(searchParam: UserAutoCompleteSearchParam): Flow<UserAutoCompleteResponse> {
        return userRepository.findUserAutoComplete(searchParam)
            .map(userMapper::toUserAutoCompleteResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun getNamesByIds(userIds: List<String>): List<UserNameResponse> {
        return userRepository.findAllByIdIn(userIds)
            .map { user ->
                UserNameResponse(
                    userCd = user.userId,
                    userNm = user.userNm
                )
            }.toList()
    }

}
