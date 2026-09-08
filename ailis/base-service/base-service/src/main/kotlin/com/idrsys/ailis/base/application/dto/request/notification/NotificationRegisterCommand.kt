package com.idrsys.ailis.base.application.dto.request.notification

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class NotificationRegisterCommand(
    @field:NotBlank
    val notiTypeCd: String,
    @field:NotBlank
    val notiTitle: String,
    @field:NotBlank
    val notiCont: String,
    @field:NotNull
    val putupYn: Boolean = false,
    @field:NotNull
    val popNotiYn: Boolean = false,
    val topPutupStartDt: LocalDate? = null,
    val topPutupEndDt: LocalDate? = null,
    val rprsImgFileGrupId: String? = null,
    val notiAtchFileGrupId: String? = null,
    val useYn: Boolean = true,
    val notiTargetCds: List<String> = emptyList()
)
