package com.idrsys.ailis.actionlog.application.dto

import java.time.LocalDate

/**
 * BO 사용자활동로그 화면의 검색 조건.
 *
 * 기존 RDB 조회(base-service `ActionLogController`)의 조건을 그대로 옮긴 것이라
 * 화면 동작이 바뀌지 않는다. 다만 `scrnNm`은 실제로 `program_path`를 검색하는 값이었으므로
 * 이름을 실제 데이터에 맞게 `programPath`로 바꿨다.
 */
data class ActionLogSearchParam(
    /** 사용자명 부분일치. RDB의 `LIKE %값%`(대소문자 무시)와 같은 동작. */
    val userNm: String? = null,
    /** 조회 시작일(포함). 해당일 00:00:00부터. */
    val startDate: LocalDate? = null,
    /** 조회 종료일(포함). 해당일 23:59:59.999999999까지. */
    val endDate: LocalDate? = null,
    /** 화면 경로 부분일치. 화면에는 "화면명"으로 표시된다. */
    val programPath: String? = null,
)
