package com.gcgenome.alis.models

import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.format.DateTimeFormatter
import java.util.*

class RequestBundle(
    val identifier : UUID,
    val requests : List<AlisRequest>,
    val publishBy : String,
    val publishModule : String,
    val publishRequest: PublishRequest,
    val machineId : String
){
    @JsonIgnore
    lateinit var medium : Medium
    @JsonIgnore
    lateinit var kafkaInfo : Pair<Int, Long>
}

fun RequestBundle.requestString() : String{
    val requestNumber = publishRequest.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + publishRequest.requestNo.toString()
    val requestInfo = "${requestNumber}/${publishRequest.service}"
    return "요청 : $requestInfo. 요청자 : $publishBy. "
}