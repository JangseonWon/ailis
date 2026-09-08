package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.ChargeMismatchCandidateInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate

internal fun Row.toChargeMismatchCandidateInfo(): ChargeMismatchCandidateInfo {
    return ChargeMismatchCandidateInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.javaObjectType)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java) ?: "",
        custCd = this.get("cust_cd", String::class.java)!!,
        demandCharge = this.get("demand_charge", BigDecimal::class.java)!!,
        supval = this.get("supval", BigDecimal::class.java)!!,
        addtax = this.get("addtax", BigDecimal::class.java)!!
    )
}
