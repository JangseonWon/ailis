package com.idrsys.ailis.actionlog.application.dto

/**
 * base-service `GET /api/inner/users/byids` 응답에서 액션로그 enrich에 필요한 필드만 추린 것.
 *
 * 원본 UserResponse에는 필드가 훨씬 많지만 Jackson의 unknown-properties 무시 기본값 덕분에 그대로 받아진다.
 * base-service가 필드를 늘려도 여기는 영향받지 않는다.
 */
data class UserSummary(
    val userId: String,
    val userNm: String? = null,
    val deptCd: String? = null,
    val dept: DeptSummary? = null,
)

/** 부서명만 쓴다. 부서코드는 UserSummary.deptCd(= cco_user.dept_cd)를 그대로 쓴다. */
data class DeptSummary(
    val deptNm: String? = null,
)
