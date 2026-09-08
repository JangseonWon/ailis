package com.idrsys.ailis.datacoll.domain.model.lims

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * LimsResampleOrigin 판정 규칙 테스트
 *
 * 핵심 검증 대상은 "TA0093 행이 있지만 값이 비어 있으면 리샘플이 아니다"이다.
 * 이 케이스가 기존 로직에서 resample=true, resample_origin=null로 오전송되던 결함이다.
 */
class LimsResampleOriginTest {

    private fun ref(refCd: String, refCont: String?) = RefItemDto(refCd = refCd, refCont = refCont)

    @Test
    fun `참조항목이 없으면 리샘플이 아니다`() {
        assertNull(LimsResampleOrigin.resolve(emptyList()))
    }

    @Test
    fun `TA0093 TA0095가 아닌 참조항목만 있으면 리샘플이 아니다`() {
        val refItems = listOf(ref("TA0090", "처방번호"), ref("TA0028", "202609031715068"))
        assertNull(LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093에 값이 있으면 그 값이 원 의뢰번호다`() {
        val refItems = listOf(ref("TA0090", "x"), ref("TA0093", "202609031715068"))
        assertEquals("202609031715068", LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093 행이 있어도 값이 빈 문자열이면 리샘플이 아니다`() {
        // 기존 결함: 행 존재만으로 true 판정 → 일반 의뢰가 resample=true, origin=null로 전송됨
        val refItems = listOf(ref("TA0093", ""))
        assertNull(LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093 값이 공백만이거나 null이어도 리샘플이 아니다`() {
        assertNull(LimsResampleOrigin.resolve(listOf(ref("TA0093", "   "))))
        assertNull(LimsResampleOrigin.resolve(listOf(ref("TA0093", null))))
    }

    @Test
    fun `TA0093이 빈 값이고 TA0095에 값이 있으면 TA0095 값을 쓴다`() {
        val refItems = listOf(ref("TA0093", ""), ref("TA0095", "202601013334444"))
        assertEquals("202601013334444", LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093 없이 TA0095만 값이 있으면 TA0095 값을 쓴다`() {
        val refItems = listOf(ref("TA0095", "202601013334444"))
        assertEquals("202601013334444", LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093과 TA0095 모두 값이 있으면 TA0093이 우선한다`() {
        // 목록 순서와 무관하게 TA0093이 우선해야 하므로 TA0095를 앞에 둔다
        val refItems = listOf(ref("TA0095", "202601013334444"), ref("TA0093", "202609031715068"))
        assertEquals("202609031715068", LimsResampleOrigin.resolve(refItems))
    }

    @Test
    fun `TA0093 행이 여러 개면 값이 있는 첫 행을 쓴다`() {
        val refItems = listOf(ref("TA0093", ""), ref("TA0093", "202609031715068"))
        assertEquals("202609031715068", LimsResampleOrigin.resolve(refItems))
    }
}
