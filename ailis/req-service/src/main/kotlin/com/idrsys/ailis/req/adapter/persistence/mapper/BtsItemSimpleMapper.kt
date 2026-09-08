package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse
import io.r2dbc.spi.Row

internal fun Row.toBtsItemSimpleResponse(): BtsItemSimpleResponse {
    return BtsItemSimpleResponse(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!
    )
}
