package com.idrsys.ailis.req.application.dto.response

data class LimsRetryResult(
    val success: Boolean,
    val errorResponse: String?,
    val httpStatus: Int?
)
