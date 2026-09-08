package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgRegisterCommand
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgUpdateCommand
import com.idrsys.ailis.req.application.dto.response.AmtChgDetailResponse
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import com.idrsys.ailis.req.application.dto.response.ApprovalLineResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface AmtChgUseCase {
    suspend fun getAmtChgPage(searchParam: AmtChgSearchParam, pageable: Pageable, userId: String, userRoles: List<String>): Page<AmtChgListResponse>
    suspend fun getAmtChgDetail(amtChgId: String): AmtChgDetailResponse
    suspend fun registerAmtChg(command: AmtChgRegisterCommand, userId: String): String
    suspend fun updateAmtChg(amtChgId: String, command: AmtChgUpdateCommand, userId: String)
    suspend fun deleteAmtChg(amtChgId: String, userId: String, userRoles: List<String>)
    suspend fun requestApproval(amtChgId: String, userId: String)
    suspend fun approveAmtChg(amtChgId: String, apprMemo: String?, userId: String)
    suspend fun getApprovalLine(userId: String, apprDocTypeCd: String): List<ApprovalLineResponse>
}
