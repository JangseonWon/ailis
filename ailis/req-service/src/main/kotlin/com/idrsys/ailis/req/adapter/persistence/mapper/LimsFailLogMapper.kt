package com.idrsys.ailis.req.adapter.persistence.mapper

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.query.LimsFailLogInfo
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import com.idrsys.ailis.req.application.dto.response.NullFieldInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

private val nullFieldTypeRef = object : TypeReference<List<NullFieldInfo>>() {}

internal fun Row.toLimsFailLogResponse(objectMapper: ObjectMapper): LimsFailLogResponse {
    val nullFieldsRaw = this.get("null_fields_text", String::class.java)
    val nullFields = nullFieldsRaw?.let {
        try { objectMapper.readValue(it, nullFieldTypeRef) } catch (e: Exception) { null }
    }
    return LimsFailLogResponse(
        limsFailId = this.get("lims_fail_id", String::class.java)!!,
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        sendJson = this.get("send_json", String::class.java),
        errorResponse = this.get("error_response", String::class.java),
        httpStatus = this.get("http_status", Integer::class.java)?.toInt(),
        nullFields = nullFields,
        resolvedYn = this.get("resolved_yn", Boolean::class.java) ?: false,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!
    )
}

internal fun Row.toLimsFailLogInfo(): LimsFailLogInfo {
    return LimsFailLogInfo(
        limsFailId = this.get("lims_fail_id", String::class.java)!!,
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        sendJson = this.get("send_json", String::class.java)!!
    )
}
