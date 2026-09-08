package com.idrsys.ailis.bogateway.infrastructure.dto

import com.idrsys.event.kafka.producer.VersionDto
import java.time.LocalDateTime

data class ActionLogDto(
    val pageUrl: String,
    val requestUrl: String,
    val apiMethod: String,
    val reqParam: String?,
    val accessIpAddr: String?,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val reqUser: String
) : VersionDto {
    override fun getVersion(): String = "1.0"
}
