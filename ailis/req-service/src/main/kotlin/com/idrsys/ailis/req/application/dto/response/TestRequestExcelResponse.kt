package com.idrsys.ailis.req.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDate
import java.time.LocalDateTime

data class TestRequestExcelResponse(
    @ExcelColumn("상태")
    val reqStatNm: String?,
    @ExcelColumn("구분")
    val reqDivCd: String?,
    @ExcelColumn("의뢰일자")
    val tstReqDt: LocalDate,
    @ExcelColumn("의뢰번호")
    val tstReqNo: String,
    @ExcelColumn("타기관등록번호")
    val genomeRegNo: String?,
    @ExcelColumn("거래처코드")
    val directAcctCd: String,
    @ExcelColumn("거래처명")
    val directAcctNm: String?,
    @ExcelColumn("재수탁거래처")
    val custNm: String?,
    @ExcelColumn("수진자명")
    val patNm: String?,
    @ExcelColumn("나이")
    val patAge: Int?,
    @ExcelColumn("성별")
    val patGenderCd: String?,
    @ExcelColumn("생년월일")
    val patBday: LocalDate?,
    @ExcelColumn("차트번호")
    val hospChartNo: String?,
    @ExcelColumn("검사코드")
    val tstCd: String,
    @ExcelColumn("검사항목명")
    val tstNm: String?,
    @ExcelColumn("검체명")
    val spcmNm: String?,
    @ExcelColumn("기타메모")
    val memo: String?,
    @ExcelColumn("결과보고예정일")
    val tstTatDt: LocalDate?,
    @ExcelColumn("지놈예정일")
    val limsTatDt: LocalDate?,
    @ExcelColumn("등록자")
    val creator: String?,
    @ExcelColumn("등록일시")
    val createDtime: LocalDateTime?,
    @ExcelColumn("동의서")
    val agmtRegYn: String?,
    @ExcelColumn("의뢰서")
    val reqRegYn: String?,
    @ExcelColumn("검사종료일")
    val limsRcvDtime: LocalDateTime?,
    @ExcelColumn("운송사")
    val awbComNm: String?,
    @ExcelColumn("운송번호")
    val awbNo: String?,
)
