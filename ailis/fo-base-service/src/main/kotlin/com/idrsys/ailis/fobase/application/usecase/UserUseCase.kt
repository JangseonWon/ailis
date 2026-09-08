package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.UserAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.UserNameResponse
import com.idrsys.ailis.fobase.application.dto.response.UserResponse
import com.idrsys.ailis.fobase.domain.model.User
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserUseCase {
    suspend fun getUsers(): Flow<UserResponse>
    suspend fun getUser(id: String): UserResponse
    suspend fun getUsersByIds(userIds: List<String>): List<UserResponse>
    suspend fun getUsersWithDept(searchParam: UserSearchParam): Flow<UserResponse>
    suspend fun getUserPage(searchParam: UserSearchParam, pageable: Pageable): Page<UserResponse>
    suspend fun registerUser(command: UserRegisterCommand, creator: String): UserResponse
    suspend fun updateUser(userId: String, command: UserUpdateCommand, updater: String): UserResponse
    suspend fun incrementLoginFailNum(adminId: String): User
    suspend fun clearLoginFailNum(adminId: String): User
    suspend fun resetPassword(userId: String, updater: String)
    fun getUserAutoCompleteList(searchParam: UserAutoCompleteSearchParam): Flow<UserAutoCompleteResponse>
    suspend fun getNamesByIds(userIds: List<String>): List<UserNameResponse>


}
