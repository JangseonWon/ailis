package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.base.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.domain.model.User
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserUseCase {
    suspend fun getUsers(): Flow<UserResponse>
    suspend fun getUser(id: String): UserResponse
    fun getUsersWithDept(searchParam: UserSearchParam): Flow<UserResponse>
    suspend fun getUserPage(searchParam: UserSearchParam, pageable: Pageable): Page<UserResponse>
    suspend fun registerUser(command: UserRegisterCommand, creator: String): UserResponse
    suspend fun updateUser(userId: String, command: UserUpdateCommand, updater: String): UserResponse
    suspend fun incrementLoginFailNum(adminId: String): User
    suspend fun clearLoginFailNum(adminId: String): User
    suspend fun resetPassword(userId: String, updater: String)
}
