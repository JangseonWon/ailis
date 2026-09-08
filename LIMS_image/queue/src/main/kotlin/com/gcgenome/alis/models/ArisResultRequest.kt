package com.gcgenome.alis.models

data class ArisResultRequest(
    val rstShort: String,
    val rstTxt: String,
    val subResults: List<SubResult>
)

