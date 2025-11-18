package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.base.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.usecase.UserUseCase
import com.idrsys.ailis.base.domain.model.User
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.DepartmentMapper
import com.idrsys.ailis.base.shared.mapper.UserMapper
import kotlinx.coroutines.flow.Flow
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
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserCustomRepository,
    private val passwordEncoder: PasswordEncoder,
    private val userMapper: UserMapper,
    private val departmentMapper: DepartmentMapper
) : UserUseCase {
    override suspend fun getUsers(): Flow<UserResponse> {
        return userRepository.findAll().map(userMapper::toResponse)
    }

    override suspend fun getUser(id: String): UserResponse {
        val (user, dept) = userRepository.findUserWithDeptById(id)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $id")

        val deptResponse = dept?.let(departmentMapper::toDetailResponse)
        return userMapper.toResponse(user).copy(dept = deptResponse)
    }

    override fun getUsersWithDept(searchParam: UserSearchParam): Flow<UserResponse> {
        return userRepository.findUsersWithDept(searchParam, Pageable.unpaged())
            .map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }
    }

    override suspend fun getUserPage(searchParam: UserSearchParam, pageable: Pageable): Page<UserResponse> {
        val total = userRepository.countUsers(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val users = userRepository.findUsersWithDept(searchParam, pageable)
            .map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }.toList()

        return PageImpl(users, pageable, total)
    }

    @Transactional(readOnly = false)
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

    @Transactional(readOnly = false)
    override suspend fun updateUser(userId: String, command: UserUpdateCommand, updater: String): UserResponse {
        val user = userRepository.findById(userId)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $userId")

        val now = LocalDateTime.now()
        user.update(command)
        user.auditUpdate(updater, now)

        val updateUser = userRepository.save(user)
        return userMapper.toResponse(updateUser)
    }
    @Transactional(readOnly = false)
    override suspend fun resetPassword(userId: String, updater: String) {
        val user = userRepository.findById(userId)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: $userId")

        val now = LocalDateTime.now()
        val encoded = passwordEncoder.encode("test1234")

        user.resetPassword(encoded, now)
        user.auditUpdate(updater, now)

        userRepository.save(user)
    }

    @Transactional(readOnly = false)
    override suspend fun incrementLoginFailNum(adminId: String): User =
        userRepository.findById(adminId)?.apply {
            this.incrementLoginFailNum()
            userRepository.save(this)
        } ?: throw IllegalArgumentException("존재하지 않는 사용자 ID입니다: $adminId")

    @Transactional(readOnly = false)
    override suspend fun clearLoginFailNum(adminId: String): User =
        userRepository.findById(adminId)?.apply {
            this.clearLoginFailNum()
            userRepository.save(this)
        } ?: throw IllegalArgumentException("존재하지 않는 사용자 ID입니다: $adminId")
}
