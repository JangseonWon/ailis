package com.idrsys.ailis.sales.adapter.persistence.mapper

import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import io.r2dbc.spi.Row
import java.math.BigDecimal

internal fun Row.toCollectionBillDetailResponse(): CollectionBillDetailResponse {
    return CollectionBillDetailResponse(
        colbillDetailId = this.get("colbill_detail_id", String::class.java)!!,
        colbillId = this.get("colbill_id", String::class.java)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = this.get("cust_nm", String::class.java),
        payAmt = this.get("pay_amt", BigDecimal::class.java)!!,
        remark = this.get("remark", String::class.java),
    )
}
