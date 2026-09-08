package com.idrsys.ailis.fobase.application.dto.request.notification

import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate

data class NotificationSearchParam(
    val notiTitle: String? = null,
    val notiTypeCd: String? = null,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    val startDate: LocalDate? = null,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    val endDate: LocalDate? = null,
)
