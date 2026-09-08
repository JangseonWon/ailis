package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.request.LimsResultTextCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsStatusChangeCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsTatChangeCommand
import com.idrsys.ailis.exgateway.application.dto.response.LimsReportResponse
import com.idrsys.ailis.exgateway.application.dto.response.LimsStatusResponse
import org.springframework.http.codec.multipart.FilePart

interface LimsReportUseCase {
    /** 파일 업로드 (PDF / 페이지이미지 / 통이미지) */
    suspend fun uploadFile(
        tstReqDtNo: String,
        tstCd: String,
        filePart: FilePart,
        fileTypeCd: String,
        pageNo: Int?,
        totalPageCount: Int?,
        transmissionId: String,
        updater: String
    )

    /** 결과 텍스트 */
    suspend fun saveResultText(tstReqDtNo: String, tstCd: String, command: LimsResultTextCommand, updater: String)

    /** 상태 변경 */
    suspend fun changeStatus(tstReqDtNo: String, tstCd: String, command: LimsStatusChangeCommand, updater: String)

    /** TAT 변경 */
    suspend fun changeTat(tstReqDtNo: String, tstCd: String, command: LimsTatChangeCommand, updater: String)

    /** 결과 조회 */
    suspend fun getReport(tstReqDtNo: String, tstCd: String): LimsReportResponse?

    /** 재전송을 위한 보고서 초기화 (파일 soft delete + tbs_tst_report 삭제) */
    suspend fun resetReport(tstReqDtNo: String, tstCd: String, updater: String)

    /** 첨부파일 다운로드 (base-service 프록시) */
    suspend fun downloadFile(attachedFileId: String): Pair<String, ByteArray>

    /** 검사항목 상태 조회 */
    suspend fun getStatus(tstReqDtNo: String, tstCd: String): LimsStatusResponse

    /** labs 결과 재전송 (GCLabs Genome API 재호출) */
    suspend fun resendGenomeApis(tstReqDtNo: String, tstCd: String, updater: String)

    /** PDF + 결과텍스트 통합 발행 (PDF 수신 → 이미지 변환 → 파일 업로드 → report upsert) */
    suspend fun publishReport(
        tstReqDtNo: String,
        tstCd: String,
        pdfBytes: ByteArray,
        command: LimsResultTextCommand,
        updater: String
    )
}
