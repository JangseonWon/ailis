package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import io.r2dbc.postgresql.codec.Json
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rup_excel_req_info")
class ExcelReqInfo(
    excelReqInfoId: String? = null,
    excelInfoId: String,
    tstReqDt: LocalDate,
    rowNo: Int,
    procStatCd: String,
    errMsg: String? = null,
    tstReqNo: String? = null,
    payload: Json,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "excelReqInfoId")
    @Column("excel_req_info_id")
    val excelReqInfoId: String? = excelReqInfoId

    @Column("excel_info_id")
    var excelInfoId: String = excelInfoId
        private set

    @Column("tst_req_dt")
    var tstReqDt: LocalDate = tstReqDt
        private set

    @Column("row_no")
    var rowNo: Int = rowNo
        private set

    @Column("proc_stat_cd")
    var procStatCd: String = procStatCd
        private set

    @Column("err_msg")
    var errMsg: String? = errMsg
        private set

    @Column("tst_req_no")
    var tstReqNo: String? = tstReqNo
        private set

    @Column("payload")
    var payload: Json = payload
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

    fun updateProcStat(procStatCd: String, errMsg: String?, tstReqNo: String?, updater: String) {
        this.procStatCd = procStatCd
        this.errMsg = errMsg
        this.tstReqNo = tstReqNo
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    /**
     * 수정 후 재검증 결과를 payload와 함께 반영
     */
    fun updatePayloadAndStat(payload: Json, procStatCd: String, errMsg: String?, updater: String) {
        this.payload = payload
        this.procStatCd = procStatCd
        this.errMsg = errMsg
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    /**
     * payload를 JSON 문자열로 반환
     */
    fun getPayloadAsString(): String = payload.asString() ?: "{}"
}
