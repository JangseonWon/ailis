package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstSubRstInfo
import io.r2dbc.spi.Row

internal fun Row.toTstSubRstInfo() = TstSubRstInfo(
    tstSubCd = this.get("tst_sub_cd", String::class.java)!!,
    tstRst = this.get("tst_rst", String::class.java)
)
