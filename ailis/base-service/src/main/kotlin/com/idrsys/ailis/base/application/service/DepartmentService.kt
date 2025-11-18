package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentListResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentTreeResponse
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.usecase.DepartmentUseCase
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.shared.exception.DepartmentNotFoundException
import com.idrsys.ailis.base.shared.exception.DuplicateDepartmentException
import com.idrsys.ailis.base.shared.mapper.DepartmentMapper
import com.idrsys.ailis.base.shared.mapper.UserMapper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class DepartmentService(
    private val departmentRepository: DepartmentCustomRepository,
    private val userRepository: UserCustomRepository,
    private val userMapper: UserMapper,
    private val departmentMapper: DepartmentMapper
) : DepartmentUseCase {

    override suspend fun findAll(): Flow<DepartmentResponse> {
        return departmentRepository.findAll().map(departmentMapper::toResponse)
    }

    override suspend fun findAllAsTree(): List<DepartmentTreeResponse> {
        val departments = departmentRepository.findForTree().toList()
        val departmentsByParent = departments.groupBy { if (it.upDeptCd.isNullOrBlank()) null else it.upDeptCd }

        fun buildTree(parentId: String?): List<DepartmentTreeResponse> {
            val children = departmentsByParent[parentId] ?: return emptyList()
            return children.map { dept ->
                DepartmentTreeResponse(
                    deptCd = dept.deptCd,
                    deptNm = dept.deptNm,
                    useYn = dept.useYn,
                    sortOrder = dept.sortOrder,
                    deptLvl = dept.deptLvl,
                    children = buildTree(dept.deptCd)
                )
            }
        }

        return buildTree(null)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun searchDepartments(param: DepartmentSearchParam): Flow<DepartmentListResponse> {
        return departmentRepository.findBy(param).flatMapMerge { dept ->
            flow {
                val deptHeadNm = dept.deptheadId?.let {
                    userRepository.findById(it)?.userNm
                }
                emit(DepartmentListResponse(
                    deptCd = dept.deptCd,
                    deptNm = dept.deptNm,
                    deptHeadNm = deptHeadNm,
                    useYn = dept.useYn
                ))
            }
        }
    }

    override suspend fun registerDepartment(command: DepartmentRegisterCommand, creator: String): Department {
        if (departmentRepository.existsById(command.deptCd)) {
            throw DuplicateDepartmentException("이미 존재하는 부서 ID입니다: ${command.deptCd}")
        }

        val newDepartment = departmentMapper.toDomain(command, creator, LocalDateTime.now()).apply { setAsNew() }

        return departmentRepository.save(newDepartment)
    }

    override suspend fun updateDepartment(departmentId: String, command: DepartmentUpdateCommand, updater: String): Department {
        val department = departmentRepository.findById(departmentId)
            ?: throw DepartmentNotFoundException("부서를 찾을 수 없습니다: $departmentId")

        department.update(command, updater)

        return departmentRepository.save(department)
    }

    override suspend fun findDepartmentById(departmentId: String): DepartmentDetailResponse {
        val department = departmentRepository.findById(departmentId)
            ?: throw DepartmentNotFoundException("부서를 찾을 수 없습니다: $departmentId")

        return departmentMapper.toDetailResponse(department)
    }

    override fun findAllDepartmentsByDeptTypeCd(deptTypeCd: String): Flow<DepartmentDetailResponse> {
        return departmentRepository.findByDeptTypeCd(deptTypeCd)
            .map { departmentMapper.toDetailResponse(it) }
    }

    override suspend fun deleteDepartment(departmentId: String, updater: String) {
        val department = departmentRepository.findById(departmentId)
            ?: throw DepartmentNotFoundException("부서를 찾을 수 없습니다: $departmentId")

        department.delete(updater)

        departmentRepository.save(department)
    }

    override suspend fun getUsersByDepartment(departmentId: String, pageable: Pageable): Page<UserResponse> {
        val allDepartments = departmentRepository.findAll().toList()
        val departmentsByParent = allDepartments.groupBy { if (it.upDeptCd.isNullOrBlank()) null else it.upDeptCd }

        val descendantIds = mutableListOf<String>()
        fun findDescendantIds(parentId: String) {
            departmentsByParent[parentId]?.forEach { child ->
                descendantIds.add(child.deptCd)
                findDescendantIds(child.deptCd)
            }
        }

        findDescendantIds(departmentId)
        val departmentIds = descendantIds + departmentId

        val searchParam = UserSearchParam(deptCds = departmentIds)

        val actualPageable = if (pageable.isUnpaged || pageable.pageSize == Integer.MAX_VALUE) {
            Pageable.unpaged()
        } else {
            pageable
        }

        if (actualPageable.isUnpaged) {
            val usersFlow = userRepository.findUsersWithDept(searchParam, actualPageable)
            val usersList = usersFlow.map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }.toList()
            return PageImpl(usersList, Pageable.unpaged(), usersList.size.toLong())
        } else {
            val users = userRepository.findUsersWithDept(searchParam, actualPageable)

            val total = userRepository.countUsers(searchParam)

            val responses = users.map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }.toList()

            return PageImpl(responses, actualPageable, total)
        }
    }
}
