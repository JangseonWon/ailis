package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.query.DepartmentQuery
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentAutoSearchParam
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentSimpleSearchParam
import com.idrsys.ailis.fobase.application.dto.response.DeptAutoCompleteResponse
import com.idrsys.ailis.fobase.domain.model.Department
import kotlinx.coroutines.flow.Flow

interface DepartmentCustomRepository {

    suspend fun save(department: Department): Department

    suspend fun findById(deptCd: String): Department?

    suspend fun findByIdWithDeptTypes(deptCd: String): DepartmentQuery?

    suspend fun existsById(deptCd: String): Boolean

    fun findAll(): Flow<Department>

    fun findAllByIdIn(deptCds: List<String>): Flow<Department>

    fun findForTree(): Flow<Department>

    fun findBy(param: DepartmentSearchParam): Flow<Department>

    fun findByDeptTypeCd(deptTypeCd: String): Flow<Department>

    fun findBy(param: DepartmentSimpleSearchParam): Flow<Department>

    suspend fun findByKeywordForAutoComplete(param: DepartmentAutoSearchParam): List<DeptAutoCompleteResponse>

    suspend fun findDeptTypesByDeptCds(deptCds: List<String>): Map<String, List<String>>
}
