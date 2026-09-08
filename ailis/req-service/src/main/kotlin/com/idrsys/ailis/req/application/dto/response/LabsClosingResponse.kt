package com.idrsys.ailis.req.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.math.BigDecimal

class LabsClosingResponse {

    data class Summary(
        val tstReqDt: String,
        val labsReqAmt: BigDecimal,
        val genomeAmt: BigDecimal,
        val difExceptCancel: BigDecimal,
        val difIncludeCancel: BigDecimal,
    )

    data class Detail(
        val reqStgId: String,
        val labsReqNo: String,
        val labsTstCd: String,
        val labsAmt: BigDecimal?,
        val labsCanYn: String,
        val genomeCustTstReqNo: String,
        val genomeTstCd: String,
        val genomeAmt: BigDecimal?,
        val genomeCanYn: String,
        val diffAmt: BigDecimal?,
        val cancelReason: String? = null,
    )

    data class Sync(val syncCount: Int)

    data class SyncProgress(
        val current: Int,
        val total: Int,
        val done: Boolean,
        val syncCount: Int? = null,
    )

    data class SummaryExcel(
        @ExcelColumn("재단의뢰일")
        val tstReqDt: String,
        @ExcelColumn("외주의뢰금액")
        val labsReqAmt: BigDecimal,
        @ExcelColumn("GENOME금액")
        val genomeAmt: BigDecimal,
        @ExcelColumn("차액(취소제외)")
        val difExceptCancel: BigDecimal,
        @ExcelColumn("차액(취소포함)")
        val difIncludeCancel: BigDecimal,
    )

    data class DetailExcel(
        @ExcelColumn("의뢰번호(Labs)")
        val labsReqNo: String,
        @ExcelColumn("종목(Labs)")
        val labsTstCd: String,
        @ExcelColumn("금액(Labs)")
        val labsAmt: BigDecimal?,
        @ExcelColumn("취소(Labs)")
        val labsCanYn: String,
        @ExcelColumn("지놈의뢰번호")
        val genomeCustTstReqNo: String,
        @ExcelColumn("지놈종목")
        val genomeTstCd: String,
        @ExcelColumn("지놈금액")
        val genomeAmt: BigDecimal?,
        @ExcelColumn("지놈취소")
        val genomeCanYn: String,
        @ExcelColumn("차이")
        val diffAmt: BigDecimal?,
    )
}
