package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toAmtChgInfo(): AmtChgInfo {
    return AmtChgInfo(
        amtChgId = this.get("amt_chg_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.javaObjectType)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        beforeChangePrice = this.get("before_change_price", BigDecimal::class.java),
        afterChangePrice = this.get("after_change_price", BigDecimal::class.java),
        priceChangeCd = this.get("price_change_cd", String::class.java),
        tstItemSetYn = this.get("tst_item_set_yn", java.lang.Boolean::class.java)?.booleanValue(),
        apprInfoNo = this.get("appr_info_no", Long::class.javaObjectType),
        apprSubmsEmpNo = this.get("appr_subms_emp_no", String::class.java),
        apprSubmsDtime = this.get("appr_subms_dtime", LocalDateTime::class.java),
        currApprSeq = this.get("curr_appr_seq", Integer::class.javaObjectType)?.toInt(),
        lastApprStatCd = this.get("last_appr_stat_cd", String::class.java),
        apprLvlCd = this.get("appr_lvl_cd", String::class.java),
        oldTstReqDt = this.get("old_tst_req_dt", LocalDate::class.java),
        oldTstReqNo = this.get("old_tst_req_no", Long::class.javaObjectType),
        remark = this.get("remark", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
        // JOIN: rbs_patient
        custCd = this.get("cust_cd", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java),
        patientNm = this.get("pat_nm", String::class.java),
        // JOIN: bts_item
        tstNm = this.get("tst_nm", String::class.java),
        // JOIN: bts_stnd_charge
        stndPrice = this.get("stnd_price", BigDecimal::class.java),
        supval = this.get("supval", BigDecimal::class.java),
        addtax = this.get("addtax", BigDecimal::class.java)
    )
}
