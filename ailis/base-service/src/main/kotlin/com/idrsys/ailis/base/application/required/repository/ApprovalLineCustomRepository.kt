package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.approvalLine.ApprovalLineSearchParam
import com.idrsys.ailis.base.domain.model.ApprovalLine
import com.idrsys.ailis.base.domain.model.User
import kotlinx.coroutines.flow.Flow

interface ApprovalLineCustomRepository {
  suspend fun findBy(param: ApprovalLineSearchParam, user: User): Flow<ApprovalLine>

  suspend fun findIsDeptHead(userId: String, apprDocTypeCd: String): Int?
}