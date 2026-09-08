package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.TstResultCsvItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultListInfo
import com.idrsys.ailis.fotst.application.dto.query.TstResultMasterItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultPatientDetail
import com.idrsys.ailis.fotst.application.dto.query.TstResultSubRstItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultTstItemOption
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toTstResultListInfo(): TstResultListInfo {
    return TstResultListInfo(
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        patNm = this.get("pat_nm", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        deliveryYn = this.get("delivery_yn", java.lang.Boolean::class.java)?.booleanValue(),
    )
}

internal fun Row.toTstResultPatientDetail(): TstResultPatientDetail {
    return TstResultPatientDetail(
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        patNm = this.get("pat_nm", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        midReportDtime = this.get("mid_report_dtime", LocalDateTime::class.java),
        finalReportDtime = this.get("final_report_dtime", LocalDateTime::class.java),
    )
}

internal fun Row.toTstResultMasterItem(): TstResultMasterItem {
    return TstResultMasterItem(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        atchGrupId = this.get("atch_grup_id", String::class.java),
    )
}

internal fun Row.toTstResultSubRstItem(): TstResultSubRstItem = TstResultSubRstItem(
    tstSubCd = this.get("tst_sub_cd", String::class.java)!!,
    tstRst = this.get("tst_rst", String::class.java),
    beforeTstYn = this.get("before_tst_yn", java.lang.Boolean::class.java)?.booleanValue(),
    beforeTstDt = this.get("before_tst_dt", LocalDate::class.java),
    beforeTstRst = this.get("before_tst_rst", String::class.java),
)

internal fun Row.toTstResultCsvItem(): TstResultCsvItem = TstResultCsvItem(
    tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
    hospChartNo = this.get("hosp_chart_no", String::class.java),
    memo = this.get("memo", String::class.java),
    patNm = this.get("pat_nm", String::class.java),
    tstCd = this.get("tst_cd", String::class.java)!!,
    custCd = this.get("cust_cd", String::class.java),
    tstNm = this.get("tst_nm", String::class.java)!!,
    tstRst = this.get("tst_rst", String::class.java),
)

internal fun Row.toTstResultTstItemOption(): TstResultTstItemOption = TstResultTstItemOption(
    tstCd = this.get("tst_cd", String::class.java)!!,
    tstNm = this.get("tst_nm", String::class.java)!!,
)
