package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterAllCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRevalidateCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelRegisterAllResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoRevalidateResponse
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface ExcelReqInfoUseCase {
    suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse>
    fun getFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfoResponse>
    suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>
    suspend fun registerExcelRequest(command: ExcelReqInfoRegisterCommand, creator: String, frgnAcctYn: Boolean = false): TstRequestSaveResponse

    /**
     * 엑셀 파일 전체 행 의뢰 일괄 등록 (해외 FO 저장 시)
     * - 전체 행이 VALID_OK여야 하며, 행별 1의뢰를 의뢰대기(RQST_W)로 생성하고 행에 의뢰번호를 기록
     */
    suspend fun registerAllExcelRequests(command: ExcelReqInfoRegisterAllCommand, directAcctCd: String, creator: String): ExcelRegisterAllResponse

    /**
     * 수정된 엑셀 행 재검증 및 저장
     * - 업로드 시점과 동일한 검증 로직(필드 정규식 + 검사코드 매칭 + 생년월일 형식)을 재사용
     */
    suspend fun revalidateRows(command: ExcelReqInfoRevalidateCommand, updater: String, frgnAcctYn: Boolean = false): ExcelReqInfoRevalidateResponse
}
