package com.idrsys.ailis.req.application.required.repository.tstReport

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import java.time.LocalDate

interface TstReportInnerRepository {
    suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportInfo?
    suspend fun findByKeys(keys: List<Triple<LocalDate, Long, String>>): List<TstReportInfo>
    suspend fun upsert(command: TstReportUpsertCommand): TstReportInfo
    suspend fun replace(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportReplaceCommand): TstReportInfo
    suspend fun patchAttachment(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportAttachmentPatchCommand): Int
    suspend fun patchResultText(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, command: TstReportResultTextPatchCommand): Int
    suspend fun deleteByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int
    suspend fun deleteWithHistory(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int
}
