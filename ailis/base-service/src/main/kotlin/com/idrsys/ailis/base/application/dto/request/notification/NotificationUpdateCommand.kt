package com.idrsys.ailis.base.application.dto.request.notification

import java.time.LocalDate

data class NotificationUpdateCommand(
    val notiTypeCd: String,
    val notiTitle: String,
    val notiCont: String,
    val putupYn: Boolean,
    val popNotiYn: Boolean,
    val topPutupStartDt: LocalDate?,
    val topPutupEndDt: LocalDate?,
    val rprsImgFileGrupId: String?,
    val notiAtchFileGrupId: String?,
    val useYn: Boolean,
    val notiTargetCds: List<String> = emptyList()
)
