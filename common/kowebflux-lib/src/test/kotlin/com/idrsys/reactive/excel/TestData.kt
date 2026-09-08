package com.idrsys.reactive.excel

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDateTime

/**
 * Test data class for Excel generation tests
 */
data class SampleExcelData(
    @ExcelColumn("ID")
    val id: Long,

    @ExcelColumn("이름")
    val name: String,

    @ExcelColumn("나이")
    val age: Int,

    @ExcelColumn("급여")
    val salary: Double,

    @ExcelColumn("활성화")
    val active: Boolean,

    @ExcelColumn("설명")
    val description: String?
)

/**
 * Simple test data class
 */
data class SimpleData(
    @ExcelColumn("번호")
    val number: Int,

    @ExcelColumn("내용")
    val content: String
)
