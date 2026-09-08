package com.greencross.lis.r2dbc

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("handbook_test")
data class Test (
    @Id val id: String,
    val effectiveDate: LocalDateTime,
    val expiryDate: LocalDateTime?,
    val code: String,
    val labs: String?
)