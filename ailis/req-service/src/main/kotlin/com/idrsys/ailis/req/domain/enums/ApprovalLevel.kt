package com.idrsys.ailis.req.domain.enums

/**
 * 결재레벨 코드
 * - DB: csy_system_code.cate_cd = 'APLV'
 */
enum class ApprovalLevel(val code: String) {
    TEAM_LEADER("APLV_1"),      // 팀장 전결
    DIVISION_HEAD("APLV_3");    // 본부장 전결

    companion object {
        fun fromCode(code: String?): ApprovalLevel? = entries.find { it.code == code }
    }
}
