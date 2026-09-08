package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.domain.model.Patient
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [Patient] entity.
 */
internal fun Row.toPatient(): Patient {
    return Patient(
        patientId = this.get("patient_id", String::class.java),
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstReqPathCd = this.get("tst_req_path_cd", String::class.java),
        tstReqDivCd = this.get("tst_req_div_cd", String::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        patNm = this.get("pat_nm", String::class.java),
        patRrn1 = this.get("pat_rrn1", String::class.java),
        patRrn2 = this.get("pat_rrn2", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        patAge = this.get("pat_age", Int::class.javaObjectType),
        patEmail = this.get("pat_email", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctBar = this.get("direct_acct_bar", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        memo = this.get("memo", String::class.java),
        reportLanCd = this.get("report_lan_cd", String::class.java)!!,
        remark = this.get("remark", String::class.java),
        reqRegYn = this.get("req_reg_yn", Boolean::class.java)!!,
        agmtRegYn = this.get("agmt_reg_yn", Boolean::class.java)!!,
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        spcmTakeDt = this.get("spcm_take_dt", LocalDate::class.java),
        spcmCnt = this.get("spcm_cnt", Int::class.javaObjectType),
        atchFileGrupId = this.get("atch_file_grup_id", String::class.java),
        limsApplyCd = this.get("lims_apply_cd", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}
