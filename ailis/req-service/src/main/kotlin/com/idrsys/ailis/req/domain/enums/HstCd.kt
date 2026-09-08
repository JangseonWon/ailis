package com.idrsys.ailis.req.domain.enums

/**
 * 이력 코드 (hst_cd)
 * - DB: csy_system_code.cate_cd = 'HST'
 */
enum class HstCd(val code: String) {
    CREATE("HST_C"),    // 신규 생성
    MODIFY("HST_M"),    // 수정
    DELETE("HST_D"),    // 삭제
    LIMS("HST_LM"),     // LIMS 처리
}
