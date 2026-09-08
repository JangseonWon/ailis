package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDateTime

data class UploadFileInfoResponse(
    val uploadFileInfoId: String,
    val fileName: String,
    val message: String = "파일 업로드 및 임시 저장 성공",
    val uploadedAt: LocalDateTime = LocalDateTime.now()
)