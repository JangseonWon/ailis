package com.gcgenome.alis.models

import com.fasterxml.jackson.annotation.JsonProperty

data class ArisStateResponse(
    @JsonProperty("tst_req_stat_cd")
    val tstReqStatCd: String
)
