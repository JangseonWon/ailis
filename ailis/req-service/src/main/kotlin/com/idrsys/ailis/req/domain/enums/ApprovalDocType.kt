package com.idrsys.ailis.req.domain.enums

/**
 * 결재문서유형 코드
 * - DB: csy_system_code.cate_cd = 'APDC'
 */
enum class ApprovalDocType(val code: String) {
    EXAM_TEST("APDC_ET"),   // 시검
    CANCEL("APDC_CN");      // 취소

    companion object {
        fun fromCode(code: String?): ApprovalDocType? = entries.find { it.code == code }
    }
}
