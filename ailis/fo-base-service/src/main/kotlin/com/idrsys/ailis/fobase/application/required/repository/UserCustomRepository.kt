package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.query.UserAutoCompleteInfo
import com.idrsys.ailis.fobase.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.fobase.domain.model.Department
import com.idrsys.ailis.fobase.domain.model.User
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface UserCustomRepository {

    fun findAll(): Flow<User>

    suspend fun save(user: User): User

    suspend fun findById(userId: String): User?

    suspend fun findUserWithDeptById(userId: String): Pair<User, Department?>?

    suspend fun existsById(userId: String): Boolean

    suspend fun countUsers(searchParam: UserSearchParam): Long

    fun findUsers(searchParam: UserSearchParam, pageable: Pageable): Flow<User>

    fun findUsersWithDept(searchParam: UserSearchParam, pageable: Pageable): Flow<Pair<User, Department?>>

    fun findAllByIdIn(userIds: List<String>): Flow<User>

    fun findAllWithDeptByIdIn(userIds: List<String>): Flow<Pair<User, Department?>>

    fun findUserAutoComplete(searchParam: UserAutoCompleteSearchParam): Flow<UserAutoCompleteInfo>
}
