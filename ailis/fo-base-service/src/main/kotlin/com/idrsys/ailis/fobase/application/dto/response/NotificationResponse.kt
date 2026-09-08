package com.idrsys.ailis.fobase.application.dto.response

import java.time.LocalDateTime

data class NotificationResponse(
    val notiId: Long,
    val notiTypeCd: String,
    val notiTitle: String,
    val notiCont: String,
    val putupYn: Boolean,
    val popNotiYn: Boolean,
    val readCnt: Int?,
    val rprsImgFileGrupId: String?,
    val notiAtchFileGrupId: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val creatorNm: String? = null,
    val deptNm: String? = null,
)

data class NotificationSummaryResponse(
    val notiId: Long,
    val notiTitle: String,
)
