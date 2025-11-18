package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.asFlow
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import com.idrsys.reactive.config.ReactiveExcelAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.returnResult
import org.springframework.web.reactive.function.server.*
import java.io.ByteArrayInputStream
import kotlin.test.assertEquals

@WebFluxTest
@ContextConfiguration(classes = [ExcelDownloadIntegrationTest.TestConfig::class])
@TestPropertySource(properties = [
    "comm-on.reactive.excel.enabled=true"
])
class ExcelDownloadIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Configuration
    @Import(ReactiveExcelAutoConfiguration::class)
    class TestConfig {

        @Bean
        fun excelRouter(excelWriter: ReactiveExcelWriter) = coRouter {
            GET("/api/excel/download") {
                val data = listOf(
                    SimpleData(1, "Test 1"),
                    SimpleData(2, "Test 2"),
                    SimpleData(3, "Test 3")
                )
                ServerResponse.ok().excel(data, SimpleData::class, "test-report", excelWriter)
            }

            GET("/api/excel/download-flow") {
                val dataFlow = listOf(
                    SampleExcelData(1L, "홍길동", 30, 50000.0, true, "설명1"),
                    SampleExcelData(2L, "김철수", 25, 45000.0, false, "설명2")
                ).asFlow()

                ServerResponse.ok().excel(dataFlow, SampleExcelData::class, "sample-report", excelWriter)
            }
        }
    }

    @Test
    fun `should download Excel file successfully`() {
        // When & Then
        val result = webTestClient
            .get()
            .uri("/api/excel/download")
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .expectHeader().valueMatches("Content-Disposition", "attachment; filename=\"test-report\\.xlsx\"")
            .returnResult<ByteArray>()

        // Verify Excel content
        val responseBytes = result.responseBody.blockFirst()
        assert(responseBytes != null)
        assert(responseBytes!!.isNotEmpty())

        // Verify Excel structure
        val workbook = XSSFWorkbook(ByteArrayInputStream(responseBytes))
        val sheet = workbook.getSheetAt(0)

        // Verify header
        val headerRow = sheet.getRow(0)
        assertEquals("번호", headerRow.getCell(0).stringCellValue)
        assertEquals("내용", headerRow.getCell(1).stringCellValue)

        // Verify data rows
        assertEquals(4, sheet.physicalNumberOfRows) // header + 3 data rows

        val firstDataRow = sheet.getRow(1)
        assertEquals(1.0, firstDataRow.getCell(0).numericCellValue, 0.001)
        assertEquals("Test 1", firstDataRow.getCell(1).stringCellValue)

        workbook.close()
    }

    @Test
    fun `should download Excel from Flow successfully`() {
        // When & Then
        val result = webTestClient
            .get()
            .uri("/api/excel/download-flow")
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .expectHeader().valueMatches("Content-Disposition", "attachment; filename=\"sample-report\\.xlsx\"")
            .returnResult<ByteArray>()

        // Verify Excel content
        val responseBytes = result.responseBody.blockFirst()
        assert(responseBytes != null)

        val workbook = XSSFWorkbook(ByteArrayInputStream(responseBytes!!))
        val sheet = workbook.getSheetAt(0)

        // Verify Korean headers
        val headerRow = sheet.getRow(0)
        assertEquals("ID", headerRow.getCell(0).stringCellValue)
        assertEquals("이름", headerRow.getCell(1).stringCellValue)
        assertEquals("나이", headerRow.getCell(2).stringCellValue)

        // Verify data
        val firstDataRow = sheet.getRow(1)
        assertEquals("홍길동", firstDataRow.getCell(1).stringCellValue)

        workbook.close()
    }
}
