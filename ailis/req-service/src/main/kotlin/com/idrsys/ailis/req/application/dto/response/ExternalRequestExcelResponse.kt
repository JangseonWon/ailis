package com.idrsys.ailis.req.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDate
import java.time.LocalDateTime

data class ExternalRequestExcelResponse(
    @ExcelColumn("거래처코드") val directAcctCd: String,
    @ExcelColumn("거래처명") val directAcctNm: String?,
    @ExcelColumn("재수탁거래처") val custNm: String,
    @ExcelColumn("지놈검사코드") val tstCd: String,
    @ExcelColumn("고객검사코드") val custTstCd: String,
    @ExcelColumn("의뢰등록일자") val tstReqDt: LocalDate,
    @ExcelColumn("연동현황") val rgstNm: String?,
    @ExcelColumn("의뢰번호") val tstReqNo: Long,
    @ExcelColumn("검체코드") val spcmCd: String,
    @ExcelColumn("검체명") val spcmNm: String?,
    @ExcelColumn("수진자명") val patNm: String,
    @ExcelColumn("차트번호") val hospChartNo: String?,
    @ExcelColumn("나이") val patAge: Int?,
    @ExcelColumn("성별") val patGenderNm: String?,
    @ExcelColumn("진료과명") val mediSbjtNm: String?,
    @ExcelColumn("담당의") val drNm: String?,
    @ExcelColumn("병동/병실") val sikRoom: String?,
    @ExcelColumn("연동완료일시") val registDtime: LocalDateTime?,
    @ExcelColumn("연동요청일시") val createDtime: LocalDateTime,
)
