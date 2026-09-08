package com.idrsys.ailis.exgateway.application.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDate
import java.time.LocalDateTime

data class LimsFileInfo(
    @JsonProperty("fileName") val fileName: String,
    @JsonProperty("url") val url: String
)

data class LimsSubResult(
    @JsonProperty("tst_sub_cd") val tstSubCd: String,
    @JsonProperty("tst_rst") val tstRst: String?
)

data class LimsStatusResponse(
    @JsonProperty("tst_req_stat_cd") val tstReqStatCd: String?,
    @JsonProperty("closing_cd") val closingCd: String?
)

data class LimsReportResponse(
    @JsonProperty("tst_report_id") val tstReportId: String,
    @JsonProperty("tst_req_dt") val tstReqDt: LocalDate,
    @JsonProperty("tst_req_no") val tstReqNo: Long,
    @JsonProperty("tst_cd") val tstCd: String,
    @JsonProperty("memo") val memo: String?,
    @JsonProperty("lims_rcv_dtime") val limsRcvDtime: LocalDateTime?,
    @JsonProperty("rst_short") val rstShort: String?,
    @JsonProperty("rst_txt") val rstTxt: String?,
    @JsonProperty("files") val files: List<LimsFileInfo>,
    @JsonProperty("status_cd") val statusCd: String?,
    @JsonProperty("delivery_yn") val deliveryYn: Boolean,
    @JsonProperty("creator") val creator: String,
    @JsonProperty("create_dtime") val createDtime: LocalDateTime,
    @JsonProperty("updater") val updater: String,
    @JsonProperty("update_dtime") val updateDtime: LocalDateTime,
    @JsonProperty("sub_results") val subResults: List<LimsSubResult>?
)
