package com.idrsys.reactive.utils

import com.idrsys.web.utils.SearchParamParser
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

class SearchParamParserTest {

    @Test
    fun simpleParseTest() {
        val result = SearchParamParser.parseToSearchDto(
            "ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D",
            SearchTestDto::class.java
        )

        assertNotNull(result)
        assertEquals(504002L, result.ordStatusCd)
        assertEquals("ordNo", result.searchType)
        assertEquals("", result.searchVal)
    }

    @Test
    fun parameterizedParseTest() {
        val result = SearchParamParser.parseToSearchDto(
            "ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D,payTpCd%3D503010,payTpCd%3D503020,testDate%3D2020-07-21,testLocalDate%3D2020-07-21,testLocalTime%3D13:06:00,testLocalDateTime%3D2020-07-21%2013:06:00",
            SearchTestDto::class.java
        )

        assertNotNull(result)
        assertEquals(504002L, result.ordStatusCd)
        assertEquals("ordNo", result.searchType)
        assertEquals("", result.searchVal)
        assertEquals(2, result.payTpCd?.size)
        assertEquals(503010L, result.payTpCd?.get(0))
        assertEquals(503020L, result.payTpCd?.get(1))

        val expectedDate: java.util.Date = java.sql.Date.valueOf("2020-07-21")
        assertEquals(expectedDate, result.testDate)

        val expectedLocalDate = LocalDate.parse("2020-07-21")
        assertEquals(expectedLocalDate, result.testLocalDate)

        val expectedLocalTime = LocalTime.parse("13:06:00")
        assertEquals(expectedLocalTime, result.testLocalTime)

        val expectedLocalDateTime = LocalDateTime.parse("2020-07-21T13:06:00")
        assertEquals(expectedLocalDateTime, result.testLocalDateTime)
    }

    @Test
    fun parameterizedParseArrayTest() {
        val result = SearchParamParser.parseToSearchDto(
            "ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D,payTpCd%3D503010,payTpCd%3D503020",
            SearchArrayTestDto::class.java
        )

        assertNotNull(result)
        assertEquals(504002L, result.ordStatusCd)
        assertEquals("ordNo", result.searchType)
        assertEquals("", result.searchVal)
        assertNotNull(result.searchVal)
        assertNull(result.nullField)
        assertEquals(2, result.payTpCd?.size)
        assertEquals(503010L, result.payTpCd?.get(0))
        assertEquals(503020L, result.payTpCd?.get(1))
    }

    @Test
    fun parseWithoutEmptyTest() {
        val paramMap = SearchParamParser.parseWithoutEmpty("ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D")

        assertNotNull(paramMap)
        assertFalse(paramMap.containsKey("ordStatusGroup"))
        assertTrue(paramMap.containsKey("ordStatusCd"))
        assertTrue(paramMap.containsKey("searchType"))
        assertFalse(paramMap.containsKey("searchVal"))
        assertEquals(setOf("504002"), paramMap["ordStatusCd"])
        assertEquals(setOf("ordNo"), paramMap["searchType"])
    }

    @Test
    fun parseToMapTest() {
        val paramMap = SearchParamParser.parse("ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D")

        assertNotNull(paramMap)
        assertTrue(paramMap.containsKey("ordStatusGroup"))
        assertTrue(paramMap.containsKey("ordStatusCd"))
        assertTrue(paramMap.containsKey("searchType"))
        assertTrue(paramMap.containsKey("searchVal"))
        assertEquals(emptySet<String>(), paramMap["ordStatusGroup"])
        assertEquals(setOf("504002"), paramMap["ordStatusCd"])
        assertEquals(setOf("ordNo"), paramMap["searchType"])
        assertEquals(emptySet<String>(), paramMap["searchVal"])
    }

    @Test
    fun memberListParamTest() {
        val result = SearchParamParser.parseToSearchDto(
            "searchType%253D%2CsearchVal%253D%2CcustTp%253D%2CregDtMin%253D%2CregDtMax%253D",
            CustomerSearchDto::class.java
        )
        assertNotNull(result)
    }

    @Test
    fun parseEmptyParamTest() {
        val result = SearchParamParser.parseToSearchDto("", SearchTestDto::class.java)
        assertNotNull(result)

        val paramMap = SearchParamParser.parse("")
        assertTrue(paramMap.isEmpty())
    }

    @Test
    fun parseNullParamTest() {
        val result = SearchParamParser.parseToSearchDto(null, SearchTestDto::class.java)
        assertNotNull(result)

        val paramMap = SearchParamParser.parse(null)
        assertTrue(paramMap.isEmpty())
    }

    data class SearchTestDto(
        val ordStatusCd: Long? = null,
        val searchType: String? = null,
        val searchVal: String? = null,
        val payTpCd: List<Long>? = null,
        val testDate: Date? = null,
        val testLocalDate: LocalDate? = null,
        val testLocalTime: LocalTime? = null,
        val testLocalDateTime: LocalDateTime? = null
    )

    data class SearchArrayTestDto(
        val ordStatusCd: Long? = null,
        val searchType: String? = null,
        val searchVal: String? = null,
        val nullField: String? = null,
        val payTpCd: Array<Long>? = null
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as SearchArrayTestDto

            if (ordStatusCd != other.ordStatusCd) return false
            if (searchType != other.searchType) return false
            if (searchVal != other.searchVal) return false
            if (nullField != other.nullField) return false
            if (payTpCd != null) {
                if (other.payTpCd == null) return false
                if (!payTpCd.contentEquals(other.payTpCd)) return false
            } else if (other.payTpCd != null) return false

            return true
        }

        override fun hashCode(): Int {
            var result = ordStatusCd?.hashCode() ?: 0
            result = 31 * result + (searchType?.hashCode() ?: 0)
            result = 31 * result + (searchVal?.hashCode() ?: 0)
            result = 31 * result + (nullField?.hashCode() ?: 0)
            result = 31 * result + (payTpCd?.contentHashCode() ?: 0)
            return result
        }
    }

    data class CustomerSearchDto(
        val custTp: Long? = null,
        val regChnl: Long? = null,
        val regDtMin: LocalDate? = null,
        val regDtMax: LocalDate? = null,
        val addr1: String? = null,
        val searchType: String? = null,
        val searchVal: String? = null
    )
}
