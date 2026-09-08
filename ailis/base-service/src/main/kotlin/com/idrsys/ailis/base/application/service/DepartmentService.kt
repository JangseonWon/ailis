package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.department.DepartmentAutoSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSimpleSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentListResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentListSimpleResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentTreeResponse
import com.idrsys.ailis.base.application.dto.response.DeptAutoCompleteResponse
import com.idrsys.ailis.base.application.dto.response.DeptTypeResponse
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.usecase.DepartmentUseCase
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.application.required.repository.DeptTypeCustomRepository
import com.idrsys.ailis.base.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.domain.model.DeptType
import com.idrsys.ailis.base.shared.exception.DepartmentNotFoundException
import com.idrsys.ailis.base.shared.exception.DuplicateDepartmentException
import com.idrsys.ailis.base.shared.mapper.DepartmentMapper
import com.idrsys.ailis.base.shared.mapper.UserMapper
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class DepartmentService(
    private val departmentRepository: DepartmentCustomRepository,
    private val deptTypeRepository: DeptTypeCustomRepository,
    private val userRepository: UserCustomRepository,
    private val sysCodeRepository: SysCodeCustomRepository,
    private val userMapper: UserMapper,
    private val departmentMapper: DepartmentMapper
) : DepartmentUseCase {

    @Transactional(readOnly = true)
    override suspend fun findAll(): Flow<DepartmentResponse> {
        return departmentRepository.findAll().map(departmentMapper::toResponse)
    }

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    override suspend fun searchDepartments(param: DepartmentSearchParam, auth: AuthenticationAdmin): Flow<DepartmentListResponse> {
        // RO_SLCP 역할을 가진 사용자는 본인의 부서만 조회 가능
        val filteredParam = if (auth.roleCodes.contains("RO_SLCP")) {
            val user = userRepository.findById(auth.adminId)
            val userDeptCd = user?.deptCd

            // DT_BC 검색 시 상위 부서 코드 사용 (DT_SO처럼 동작)
            if (param.deptTypeCd == "DT_BC" && userDeptCd != null) {
                val userDepartment = departmentRepository.findById(userDeptCd)
                val parentDeptCd = userDepartment?.upDeptCd

                if (parentDeptCd != null) {
                    param.copy(deptCd = parentDeptCd)
                } else {
                    param.copy(deptCd = userDeptCd)  // 상위 부서 없으면 본인 부서 사용
                }
            } else if (userDeptCd != null) {
                // 사용자의 부서 코드가 있으면 해당 부서로 필터링
                param.copy(deptCd = userDeptCd)
            } else {
                param
            }
        } else {
            param
        }

        // 1. 부서조회
        val departments = departmentRepository.findBy(filteredParam).toList()

        // 2. 부서 소속된 ID 목록 조회
        val deptCds = departments.map { it.deptCd }.distinct()
        val userIds = departments.mapNotNull { it.deptheadId }.distinct()

        // 3. 부서 유형 일괄 조회
        val deptTypesByDeptCd = if (deptCds.isNotEmpty()) {
            departmentRepository.findDeptTypesByDeptCds(deptCds)
        } else {
            emptyMap()
        }

        // 4. 시스템 코드 조회 (DT: 부서유형)
        val deptTypeSystemCodes = if (deptTypesByDeptCd.isNotEmpty()) {
            sysCodeRepository.findByCateCds(listOf("DT"))
                .associate { it.cd to it.cdNm }
        } else {
            emptyMap()
        }

        // 5. 수집된 userId in 절 조회
        val userNameById = if (userIds.isNotEmpty()) {
            userRepository.findAllByIdIn(userIds)
                .toList()
                .associate { it.userId to it.userNm }
        } else {
            emptyMap()
        }

        // 6. userId 이름으로 치환 및 DeptTypeResponse 생성
        return flow {
            departments.forEach { dept ->
                val deptTypes = deptTypesByDeptCd[dept.deptCd]?.map { code ->
                    DeptTypeResponse(
                        deptTypeCd = code,
                        deptTypeNm = deptTypeSystemCodes[code] ?: code
                    )
                } ?: emptyList()

                emit(DepartmentListResponse(
                    deptCd = dept.deptCd,
                    deptNm = dept.deptNm,
                    deptHeadNm = dept.deptheadId?.let { userNameById[it] },
                    useYn = dept.useYn,
                    deptTypes = deptTypes,
                    branchBcd = dept.branchBcd,
                    upDeptCd = dept.upDeptCd,
                    barcodeStartNo = dept.barcodeStartNo,
                    barcodeEndNo = dept.barcodeEndNo
                ))
            }
        }
    }

    override suspend fun registerDepartment(command: DepartmentRegisterCommand, creator: String): Department {
        if (departmentRepository.existsById(command.deptCd)) {
            throw DuplicateDepartmentException("이미 존재하는 부서 ID입니다: ${command.deptCd}")
        }

        // Command → Department 직접 변환 (1단계)
        val newDepartment = departmentMapper.commandToDomain(command, creator, LocalDateTime.now())
            .apply { setAsNew() }
        val savedDepartment = departmentRepository.save(newDepartment)

        // DeptType 저장 (별도 테이블)
        saveDepartmentDeptTypes(savedDepartment.deptCd, command.deptTypes, creator)

        return savedDepartment
    }

    override suspend fun updateDepartment(departmentId: String, command: DepartmentUpdateCommand, updater: String): Department {
        val department = departmentRepository.findById(departmentId)
            ?: throw DepartmentNotFoundException("부서를 찾을 수 없습니다: $departmentId")

        department.update(command, updater)
        val updatedDepartment = departmentRepository.save(department)

        // DeptType 업데이트 (추가/삭제 처리)
        updateDepartmentDeptTypes(departmentId, command.deptTypes, updater)

        return updatedDepartment
    }

    override suspend fun upsertDepartment(command: DepartmentRegisterCommand, creator: String): Department {

        val department = departmentRepository.findById(command.deptCd)

        return department?.let {
            it.update(departmentMapper.toUpdateCommand(command), creator)
            val updated = departmentRepository.save(it)
            updateDepartmentDeptTypes(it.deptCd, command.deptTypes, creator)
            updated
        } ?: run {
            val newDepartment = departmentMapper
                .commandToDomain(command, creator, LocalDateTime.now())
                .apply { setAsNew() }

            val saved = departmentRepository.save(newDepartment)
            saveDepartmentDeptTypes(saved.deptCd, command.deptTypes, creator)
            saved
        }
    }

    @Transactional(readOnly = true)
    override suspend fun findDepartmentById(departmentId: String): DepartmentDetailResponse {
        val departmentWithDeptTypes = departmentRepository.findByIdWithDeptTypes(departmentId)
            ?: throw DepartmentNotFoundException("부서를 찾을 수 없습니다: $departmentId")

        // 시스템 코드 조회 (DT: 부서유형)
        val deptTypeSystemCodes = sysCodeRepository.findByCateCds(listOf("DT"))
        val codeNameMap = deptTypeSystemCodes.associate { it.cd to it.cdNm }

        // DeptTypeResponse 생성 (코드 -> 코드명 치환)
        val deptTypes = departmentWithDeptTypes.deptTypes.map { code ->
            DeptTypeResponse(
                deptTypeCd = code,
                deptTypeNm = codeNameMap[code] ?: code
            )
        }

        // MapStruct 자동 매핑 + deptTypes만 수동 설정
        return departmentMapper.queryToDetailResponse(departmentWithDeptTypes).copy(
            deptTypes = deptTypes
        )
    }

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    override suspend fun getUsersByDepartment(departmentId: String, param: UserSearchParam, pageable: Pageable): Page<UserResponse> {
        // TODO: 부서가 수천개 많아지게 된다면 로직 수정 필요
        val allDepartments = departmentRepository.findAll().toList()
        val departmentsByParent = allDepartments.groupBy { it.upDeptCd }

        val descendantIds = mutableListOf<String>()
        fun findDescendantIds(parentId: String) {
            departmentsByParent[parentId]?.forEach { child ->
                descendantIds.add(child.deptCd)
                findDescendantIds(child.deptCd)
            }
        }

        findDescendantIds(departmentId)
        val allDeptIds = descendantIds + departmentId

        val finalSearchParam = param.copy(deptCds = (param.deptCds ?: emptyList()) + allDeptIds)

        val actualPageable = if (pageable.isUnpaged || pageable.pageSize == Integer.MAX_VALUE) {
            Pageable.unpaged()
        } else {
            pageable
        }

        if (actualPageable.isUnpaged) {
            val usersFlow = userRepository.findUsersWithDept(finalSearchParam, actualPageable)
            val usersList = usersFlow.map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }.toList()
            return PageImpl(usersList, Pageable.unpaged(), usersList.size.toLong())
        } else {
            val users = userRepository.findUsersWithDept(finalSearchParam, actualPageable)

            val total = userRepository.countUsers(finalSearchParam)

            val responses = users.map { (user, dept) ->
                val deptResponse = dept?.let(departmentMapper::toDetailResponse)
                userMapper.toResponse(user).copy(dept = deptResponse)
            }.toList()

            return PageImpl(responses, actualPageable, total)
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getSimpleDepartments(param: DepartmentSimpleSearchParam): Flow<DepartmentListSimpleResponse> {
        val departments = departmentRepository.findBy(param)
        return departments.map { departmentMapper.toSimpleResponse(it) }
    }

    @Transactional(readOnly = true)
    override suspend fun findDepartmentsByDeptCds(deptCds: List<String>): List<DepartmentDetailResponse> {
        if (deptCds.isEmpty()) return emptyList()
        return departmentRepository.findAllByIdIn(deptCds)
            .map { departmentMapper.toDetailResponse(it) }
            .toList()
    }

    @Transactional(readOnly = true)
    override suspend fun getDeptCdsByBranchBcd(branchBcd: String): List<String> {
        return departmentRepository.findDeptCdsByBranchBcd(branchBcd)
    }

    @Transactional(readOnly = true)
    override suspend fun findDepartmentByBzoffiCd(bzoffiCd: String): DepartmentDetailResponse? {
        val dept = departmentRepository.findByBzoffiCd(bzoffiCd) ?: return null

        return DepartmentDetailResponse(
            deptCd = dept.deptCd,
            upDeptCd = dept.upDeptCd,
            deptNm = dept.deptNm,
            deptAbbrNm = dept.deptAbbrNm,
            deptEngNm = dept.deptEngNm,
            deptEngAbbrNm = dept.deptEngAbbrNm,
            deptLvl = dept.deptLvl,
            sortOrder = dept.sortOrder,
            deptheadId = dept.deptheadId,
            deptTypes = null,
            locDivCd = dept.locDivCd,
            deptOpenDt = dept.deptOpenDt,
            deptCloseDt = dept.deptCloseDt,
            telNo = dept.telNo,
            faxNo = dept.faxNo,
            zipcd = dept.zipcd,
            addr1 = dept.addr1,
            addr2 = dept.addr2,
            bzoffiCd = dept.bzoffiCd,
            useYn = dept.useYn,
            barcodeStartNo = dept.barcodeStartNo,
            barcodeEndNo = dept.barcodeEndNo,
            branchBcd = dept.branchBcd
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getTestDepartmentAutoComplete(keyword: String): List<DeptAutoCompleteResponse> {
        val params = DepartmentAutoSearchParam(
            deptTypeCd = "DT_TS",
            deptLvls = listOf<Int>(3, 4),
            keyword = keyword
        )
        return departmentRepository.findByKeywordForAutoComplete(params)
    }

    /**
     * 부서 등록 시 DeptType 저장
     */
    private suspend fun saveDepartmentDeptTypes(deptCd: String, deptTypes: List<String>, creator: String) {
        if (deptTypes.isEmpty()) return

        // Fetch ALL existing records (including soft-deleted)
        val existingDeptTypes = deptTypeRepository.findByDeptCdIncludingDeleted(deptCd).toList()
        val existingMap = existingDeptTypes.associateBy { it.deptTypeCd }

        deptTypes.forEach { typeCode ->
            val existing = existingMap[typeCode]

            when {
                existing == null -> {
                    // INSERT: New record
                    val deptType = DeptType(
                        deptTypeId = null,
                        deptCd = deptCd,
                        deptTypeCd = typeCode,
                        useYn = true,
                        creator = creator,
                        createDtime = LocalDateTime.now(),
                        updater = creator,
                        updateDtime = LocalDateTime.now()
                    )
                    deptTypeRepository.save(deptType)
                }
                existing.useYn -> {
                    // SKIP: Already active, no action needed
                }
                else -> {
                    // REACTIVATE: Soft-deleted record
                    existing.reactivate(creator)
                    deptTypeRepository.save(existing)
                }
            }
        }
    }

    /**
     * 부서 수정 시 DeptType 업데이트
     * - 추가된 타입: 새로 저장
     * - 삭제된 타입: soft delete (useYn = false)
     * - 변경 없는 타입: 유지
     * - 재활성화: soft-deleted 레코드를 다시 활성화
     */
    private suspend fun updateDepartmentDeptTypes(deptCd: String, newDeptTypes: List<String>, updater: String) {
        // 1. Fetch ALL existing records (including soft-deleted)
        val existingDeptTypes = deptTypeRepository.findByDeptCdIncludingDeleted(deptCd).toList()
        val existingMap = existingDeptTypes.associateBy { it.deptTypeCd }
        val newCodesSet = newDeptTypes.toSet()

        // 2. Process each type code in the new list
        newDeptTypes.forEach { typeCode ->
            val existing = existingMap[typeCode]

            when {
                existing == null -> {
                    // INSERT: New record
                    val deptType = DeptType(
                        deptTypeId = null,
                        deptCd = deptCd,
                        deptTypeCd = typeCode,
                        useYn = true,
                        creator = updater,
                        createDtime = LocalDateTime.now(),
                        updater = updater,
                        updateDtime = LocalDateTime.now()
                    )
                    deptTypeRepository.save(deptType)
                }
                existing.useYn -> {
                    // SKIP: Already active
                }
                else -> {
                    // REACTIVATE: Soft-deleted record
                    existing.reactivate(updater)
                    deptTypeRepository.save(existing)
                }
            }
        }

        // 3. Soft delete records NOT in new list but currently active
        existingDeptTypes
            .filter { it.useYn && it.deptTypeCd !in newCodesSet }
            .forEach {
                it.delete(updater)
                deptTypeRepository.save(it)
            }
    }
}
