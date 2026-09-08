package com.idrsys.ailis.req.application.dto.request.spcm

import java.time.LocalDate
import java.time.LocalDateTime

data class SpcmUpdateCommand(
    val parentTstReqSpcmId: String?,
    val spcmCd: String,
    val spcmStatCd: String,
    val spcmMemo: String? = null,
    val spcmTakeDt: LocalDate?,
    val spcmStrgDtime: LocalDateTime?,
    val rackCd: String? = null,
    val rackPositRow: Int? = null,
    val rackPositCol: Int? = null,
    val removeYn: Boolean
)
