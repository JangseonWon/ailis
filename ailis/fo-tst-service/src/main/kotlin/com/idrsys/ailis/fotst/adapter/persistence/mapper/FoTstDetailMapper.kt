package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.FoRefItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toFoTstItemDetailInfo(): FoTstItemDetailInfo {
    return FoTstItemDetailInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        spcmCd = this.get("spcm_cd", String::class.java),
        spcmNm = this.get("spcm_nm", String::class.java),
        awbCom = this.get("awb_com", String::class.java),
        awbNo = this.get("awb_no", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
    )
}

internal fun Row.toFoRefItemDetailInfo(): FoRefItemDetailInfo {
    return FoRefItemDetailInfo(
        refCd = this.get("ref_cd", String::class.java)!!,
        refNm = this.get("ref_nm", String::class.java)!!,
        refEngNm = this.get("ref_eng_nm", String::class.java),
        refCont = this.get("ref_cont", String::class.java)!!,
    )
}

internal fun Row.toFoTstItemListInfo(): FoTstItemListInfo {
    return FoTstItemListInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        patientId = this.get("patient_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java),
        spcmCd = this.get("spcm_cd", String::class.java),
        spcmNm = this.get("spcm_nm", String::class.java),
        awbCom = this.get("awb_com", String::class.java),
        awbNo = this.get("awb_no", String::class.java),
        patNm = this.get("pat_nm", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java),
        custCd = this.get("cust_cd", String::class.java),
    )
}
