package com.gcgenome.alis.models

import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.format.DateTimeFormatter
import java.util.*

data class AlisResponse(
    val identifier : UUID,
    val operations : Set<Operation>,
    val publishBy : String,
    val publishModule : String,
    val outcome : String,
    val details : String? = null,
    val publishRequest: PublishRequest,
    @JsonIgnore
    val medium : Medium? = null,
)

fun AlisResponse.requestString() : String{
    val requestNumber = publishRequest.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + publishRequest.requestNo.toString()
    val requestInfo = "${requestNumber}/${publishRequest.service}"
    return "요청 : $requestInfo. 요청자 : $publishBy. "
}