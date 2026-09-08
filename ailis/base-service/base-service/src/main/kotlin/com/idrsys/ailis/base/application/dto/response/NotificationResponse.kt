package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class NotificationResponse(
    val notiId: Long,
    val notiTypeCd: String,
    val notiTitle: String,
    val notiCont: String,
    val putupYn: Boolean,
    val popNotiYn: Boolean,
    val topPutupStartDt: LocalDate?,
    val topPutupEndDt: LocalDate?,
    val readCnt: Int?,
    val rprsImgFileGrupId: String?,
    val notiAtchFileGrupId: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    val notiTargetCds: List<String> = emptyList()
)
