package com.idrsys.ailis.req.application.dto.response

data class UpdateTstItemClosingMemoResponse(
    val tstItemId: String,
    val closingMemo: String? = null
)
