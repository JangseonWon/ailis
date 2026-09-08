package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.approvalLine.ApprovalLineSearchParam
import com.idrsys.ailis.base.application.dto.response.ApprovalLineResponse
import kotlinx.coroutines.flow.Flow

interface ApprovalLineUseCase {
  suspend fun findApprovalLines(param: ApprovalLineSearchParam): Flow<ApprovalLineResponse>
}