package com.idrsys.ailis.req.adapter.persistence.mapper

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.idrsys.ailis.req.application.dto.query.LimsDraftItemInfo
import com.idrsys.ailis.req.application.dto.query.RefItemSimpleInfo
import java.time.LocalDate

private val objectMapper = jacksonObjectMapper()

/**
 * Mapper for converting R2DBC fetch() row to LimsDraftItemInfo
 * ref_items_json: PostgreSQL json_agg 결과 JSON 문자열
 */
internal fun Map<String, Any?>.toLimsDraftItemInfo(): LimsDraftItemInfo {
    val refItemsJson = this["ref_items_json"] as? String ?: "[]"
    val refItems = parseRefItems(refItemsJson)

    return LimsDraftItemInfo(
        tstItemId = this["tst_item_id"] as String,
        tstReqDt = this["tst_req_dt"] as LocalDate,
        tstReqNo = (this["tst_req_no"] as Number).toLong(),
        tstCd = this["tst_cd"] as String,
        tstReqStatCd = this["tst_req_stat_cd"] as? String,
        limsTatDt = this["lims_tat_dt"] as? LocalDate,
        tstNm = this["tst_nm"] as? String,
        spcmNm = this["spcm_nm"] as? String,
        custCd = this["cust_cd"] as String,
        directAcctCd = this["direct_acct_cd"] as? String,
        directAcctBar = this["direct_acct_bar"] as? String,
        patNm = this["pat_nm"] as? String,
        patGenderCd = this["pat_gender_cd"] as? String,
        patBday = this["pat_bday"] as? LocalDate,
        patAge = (this["pat_age"] as? Number)?.toInt(),
        hospChartNo = this["hosp_chart_no"] as? String,
        mediSbjtNm = this["medi_sbjt_nm"] as? String,
        drNm = this["dr_nm"] as? String,
        sikRoom = this["sik_room"] as? String,
        spcmTakeDt = this["spcm_take_dt"] as? LocalDate,
        remark = this["remark"] as? String,
        memo = this["memo"] as? String,
        refItems = refItems
    )
}

private fun parseRefItems(json: String): List<RefItemSimpleInfo> {
    return try {
        val nodes: List<Map<String, Any?>> = objectMapper.readValue(json)
        nodes.map {
            RefItemSimpleInfo(
                refCd = it["refCd"] as String,
                refCont = it["refCont"] as? String
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
