package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import java.math.BigDecimal

/**
 * Mapper for converting R2DBC Row to UnbilledDemandSummary
 */
internal fun Map<String, Any>.toUnbilledDemandSummary(): UnbilledDemandSummary = UnbilledDemandSummary(
    custCd = this["cust_cd"] as String,
    demandType = this["demand_type"] as? String ?: "10",
    stndPrice = (this["stnd_price"] as Number).let { BigDecimal(it.toString()) },
    supval = (this["supval"] as Number).let { BigDecimal(it.toString()) },
    addtax = (this["addtax"] as Number).let { BigDecimal(it.toString()) },
    demandCharge = (this["demand_charge"] as Number).let { BigDecimal(it.toString()) },
    requestCount = (this["request_count"] as Number).toInt(),
    tstReqDivCd = this["tst_req_div_cd"] as? String,
    crcyCd = this["crcy_cd"] as? String
)
