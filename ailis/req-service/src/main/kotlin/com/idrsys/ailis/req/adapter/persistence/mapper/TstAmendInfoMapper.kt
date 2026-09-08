package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstAmendInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toTstAmendInfo(): TstAmendInfo {
    return TstAmendInfo(
        amendId = this.get("amend_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        custCd = this.get("cust_cd", String::class.java)!!,
        custTstReqNo = this.get("cust_tst_req_no", String::class.java)!!,
        custTstCd = this.get("cust_tst_cd", String::class.java)!!,
        amendStatCd = this.get("amend_stat_cd", String::class.java)!!,
        rejectReasonCd = this.get("reject_reason_cd", String::class.java),
        diffSignature = this.get("diff_signature", String::class.java),
        contentSignature = this.get("content_signature", String::class.java),
        patchPayload = this.get("patch_payload", String::class.java)!!,
        itemDiffSummary = this.get("item_diff_summary", String::class.java),
        notiRequestedYn = this.get("noti_requested_yn", java.lang.Boolean::class.java)?.booleanValue() ?: false,
        confirmUser = this.get("confirm_user", String::class.java),
        confirmDtime = this.get("confirm_dtime", LocalDateTime::class.java),
        confirmMemo = this.get("confirm_memo", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
    )
}
