package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime
import com.idrsys.web.excel.ExcelColumn

data class BatchJobInfoResponse(
    @ExcelColumn("식별자")
    val batchJobId: Long?,

    @ExcelColumn("Batch Job 이름")
    val batchJobNm: String,

    @ExcelColumn("업무구분 코드")
    val bzDivCd: String?,

    @ExcelColumn("Batch Job 설명")
    val batchJobDesc: String?,

    @ExcelColumn("Batch Job ID")
    val jobId: String?,

    @ExcelColumn("Batch 유형 코드")
    val batchTypeCd: String,

    val batchTypeCdNm: String? = null,

    @ExcelColumn("실행 스케줄")
    val runSche: String?,

    @ExcelColumn("담당자아이디")
    val picId: String?,

    @ExcelColumn("중복실행 여부")
    val dupRunYn: Boolean,

    @ExcelColumn("사용여부")
    val useYn: Boolean,

    val creator: String,

    val createDtime: LocalDateTime,

    val updater: String,

    val updateDtime: LocalDateTime
)
