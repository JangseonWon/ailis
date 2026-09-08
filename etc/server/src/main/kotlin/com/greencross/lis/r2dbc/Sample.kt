package com.greencross.lis.r2dbc

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.io.Serializable

@Table("sample")
data class Sample(
    @Id
    val id: Long,
    val remark: String
) : Serializable