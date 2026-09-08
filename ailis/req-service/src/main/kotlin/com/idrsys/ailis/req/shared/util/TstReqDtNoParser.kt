package com.idrsys.ailis.req.shared.util

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun parseTstReqDtNo(tstReqDtNo: String): Pair<LocalDate, Long> {
    if (tstReqDtNo.length != 15) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tstReqDtNo format: $tstReqDtNo")
    val tstReqDt = try {
        LocalDate.parse(tstReqDtNo.substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd"))
    } catch (e: Exception) {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date in tstReqDtNo: ${tstReqDtNo.substring(0, 8)}")
    }
    val tstReqNo = tstReqDtNo.substring(8).toLongOrNull()
        ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid number in tstReqDtNo: ${tstReqDtNo.substring(8)}")
    return Pair(tstReqDt, tstReqNo)
}
