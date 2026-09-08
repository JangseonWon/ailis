package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstReportResponse
import java.time.LocalDate

interface TstReportInnerUseCase {
    suspend fun getReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportResponse?
    suspend fun upsertReport(command: TstReportUpsertCommand): TstReportResponse
    suspend fun replaceReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportReplaceCommand): TstReportResponse
    suspend fun patchAttachment(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportAttachmentPatchCommand)
    suspend fun patchResultText(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportResultTextPatchCommand)
    suspend fun deleteReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}
