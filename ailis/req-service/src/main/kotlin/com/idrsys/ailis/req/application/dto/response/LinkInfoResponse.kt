package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class LinkInfoListResponse(
    val barcode: String,
    val clogordercode: String,
    val clogtestname: String,
    val itemcd: String,
    val reqdte: String,
    val clabregdate: LocalDate,
    val reqno: String,
    val patnm: String,
    val hosno: String,
    val idno: String,
    val age: Int,
    val sex: Char,
    val hosplc: String,
    val docnm: String,
    val sampcd: String,
    val sampnm: String,
    val hosloc: String,
    val brccd: String,
    val brcnm: String,
    val createDtime: LocalDateTime,
    val creator: String,
    val huploadtime: LocalDateTime
)
