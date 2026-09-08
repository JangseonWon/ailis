package com.idrsys.ailis.exgateway.domain.enums

enum class RequestStatusEnum(
    val code: String,
    val description: String
) {
    WAITING_REGISTRATION("RGST_IW", "신규반영대기"),
    WAITING_UPDATE("RGST_UW", "수정반영대기"),
    COMPLETED("RGST_CM", "반영완료");

    companion object {
        fun fromCode(code: String): RequestStatusEnum? {
            return entries.find { it.code == code }
        }
    }
}