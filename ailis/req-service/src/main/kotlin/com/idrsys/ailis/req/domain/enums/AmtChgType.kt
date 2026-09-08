package com.idrsys.ailis.req.domain.enums

/**
 * 시검/취소 구분 코드
 * - DB: csy_system_code.cate_cd = 'CCRS', etc1 컬럼 기준
 */
enum class AmtChgType(val code: String, val apprDocType: ApprovalDocType) {
    EXAM_TEST("S", ApprovalDocType.EXAM_TEST),  // 시검
    CANCEL("C", ApprovalDocType.CANCEL);        // 취소

    companion object {
        fun fromCode(code: String?): AmtChgType? = entries.find { it.code == code }
    }
}
