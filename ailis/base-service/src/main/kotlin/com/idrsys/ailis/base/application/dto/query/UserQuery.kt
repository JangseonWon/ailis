package com.idrsys.ailis.base.application.dto.query

data class UserAutoCompleteInfo(
    val userId: String,   // NOT NULL (PK)
    val userNm: String    // NOT NULL
)
