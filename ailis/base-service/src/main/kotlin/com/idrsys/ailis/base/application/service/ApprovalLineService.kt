package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.approvalLine.ApprovalLineSearchParam
import com.idrsys.ailis.base.application.dto.response.ApprovalLineResponse
import com.idrsys.ailis.base.application.required.repository.ApprovalLineCustomRepository
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.application.usecase.ApprovalLineUseCase
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.domain.model.User
import kotlinx.coroutines.flow.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
class ApprovalLineService (
  private val approvalLineRepository: ApprovalLineCustomRepository,
  private val userRepository: UserCustomRepository,
  private val deptRepository: DepartmentCustomRepository,
) : ApprovalLineUseCase {

  companion object {
    private const val APPR_DOC_DTL_NO_DEFAULT = "0"
    private const val APPR_DOC_DTL_NO_WITH_BASE_LINE = "1"
    private const val INITIAL_APPR_SEQ = 0
  }

  @Transactional(readOnly = true)
  override suspend fun findApprovalLines(param: ApprovalLineSearchParam): Flow<ApprovalLineResponse> {
    val requester = getRequester(param.userId) // 사용자 조회
    val dept = getDepartment(requester.deptCd) // 사용자 부서 조회
    val deptHeadId = normalizeDeptHeadId(dept.deptheadId) ?: "" // 부서장 ID 포맷

    // 기본 결재라인 조회 (문서 상세 번호 1일 때만)
    val baseApprovalLines = if (param.apprDocDtlNo == APPR_DOC_DTL_NO_WITH_BASE_LINE) {
      approvalLineRepository.findBy(param, requester)
        .map { ApprovalLineResponse(apprSeq = it.apprSeq, apprPersonEmpNo = it.apprPersonEmpNo) }
        .toList()
    } else {
      emptyList()
    }

    // 부서장 추가 여부 결정 (문서 상세 번호가 0 or 상신자가 부서장이 아닐 때)
    val deptHeadLine = if (param.apprDocDtlNo == APPR_DOC_DTL_NO_DEFAULT || requester.userId != deptHeadId) {
      ApprovalLineResponse(apprSeq = INITIAL_APPR_SEQ, apprPersonEmpNo = deptHeadId)
    } else {
      null
    }

    // 불변 리스트로 결합
    val allLines = buildList {
      addAll(baseApprovalLines)
      deptHeadLine?.let { add(it) }
    }

    return resequence(allLines).asFlow()
  }

  /** 사용자 조회 */
  private suspend fun getRequester(userId: String?): User {
    return userId?.let { userRepository.findById(it) }
      ?: throw IllegalArgumentException("사용자 없음")
  }

  /** 부서 조회 */
  private suspend fun getDepartment(deptCd: String?): Department {
    return deptCd?.let { deptRepository.findById(it) }
      ?: throw IllegalArgumentException("부서 없음")
  }

  /** 부서장 ID 포맷 (사번 앞 00 제거) */
  private fun normalizeDeptHeadId(deptHeadId: String?): String? =
    deptHeadId?.let {
      if (it.length == 8 && it.startsWith("00")) it.substring(2) else it
    }

  /** 정렬 & 재배치 */
  private fun resequence(
    list: List<ApprovalLineResponse>
  ): List<ApprovalLineResponse> =
    list.sortedBy { it.apprSeq }
      .mapIndexed { index, item ->
        item.copy(apprSeq = index + 1)
      }
}