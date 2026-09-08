package com.idrsys.ailis.base.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDate
import java.time.LocalDateTime

data class SmsLogResponse(
    val smLogId: String?,
    @ExcelColumn("발신번호")
    val smsSendNo: String,
    @ExcelColumn("수신번호")
    val smsRecvNo: String,
    @ExcelColumn("SMS내용")
    val smsMsg: String?,
    @ExcelColumn("의뢰일자")
    val tstReqDt: LocalDate?,
    @ExcelColumn("의뢰번호")
    val tstReqNo: Long?,
    @ExcelColumn("수진자명")
    val patNm: String?,
    val custCd: String?,
    @ExcelColumn("고객명")
    val custNm: String?,
    @ExcelColumn("전송성공여부")
    val sendSuccYn: Boolean,
    @ExcelColumn("에러메시지")
    val errMsg: String?,
    val atchFileGrupId: String?,
    val creator: String?,
    @ExcelColumn("전송자")
    val creatorNm: String?,
    @ExcelColumn("발송일시")
    val createDtime: LocalDateTime,
)
