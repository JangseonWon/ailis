package com.idrsys.ailis.req.application.dto.request.tstItem

import java.math.BigDecimal

data class ChargeRecalcCommand(
    val items: List<ChargeRecalcItem>
)

data class ChargeRecalcItem(
    val tstItemId: String,
    val demandCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)
