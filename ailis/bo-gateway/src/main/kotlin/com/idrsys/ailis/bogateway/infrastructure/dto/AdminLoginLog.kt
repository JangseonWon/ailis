package com.idrsys.ailis.bogateway.infrastructure.dto

import com.idrsys.event.kafka.producer.VersionDto
import java.time.LocalDateTime

data class AdminLoginLog(
    val adminId: String,
    val accessIp: String,
    val loginDtime: LocalDateTime
) : VersionDto {
    override fun getVersion(): String = "1.0"
}

data class IncrementLoginFailedCnt(
    val adminId: String
) : VersionDto {
    override fun getVersion(): String = "1.0"
}
