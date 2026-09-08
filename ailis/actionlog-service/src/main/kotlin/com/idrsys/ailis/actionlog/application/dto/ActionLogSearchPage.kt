package com.idrsys.ailis.actionlog.application.dto

import java.time.LocalDateTime

/**
 * BO 화면이 기대하는 `org.springframework.data.domain.Page` 직렬화 형태를 그대로 맞춘 응답.
 *
 * 이 서비스는 Spring Data를 쓰지 않아 `Page`를 만들 수 없으므로 같은 JSON 모양을 직접 구성한다.
 * 필드를 빼거나 이름을 바꾸면 화면의 페이지네이션이 조용히 깨지므로 주의할 것.
 */
data class ActionLogSearchPage(
    val content: List<ActionLogSearchItem>,
    /** 0부터 시작하는 현재 페이지 번호. */
    val number: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val numberOfElements: Int,
    val first: Boolean,
    val last: Boolean,
    val empty: Boolean,
) {
    companion object {
        fun of(content: List<ActionLogSearchItem>, page: Int, size: Int, totalElements: Long): ActionLogSearchPage {
            // size가 0이면 나눗셈이 터진다. 컨트롤러에서 막지만 여기서도 방어한다.
            val totalPages = if (size <= 0) 0 else ((totalElements + size - 1) / size).toInt()
            return ActionLogSearchPage(
                content = content,
                number = page,
                size = size,
                totalElements = totalElements,
                totalPages = totalPages,
                numberOfElements = content.size,
                first = page == 0,
                // 마지막 페이지 판정은 "다음 페이지가 없는가"로 본다. 결과가 0건이면 첫 페이지가 곧 마지막이다.
                last = page >= totalPages - 1,
                empty = content.isEmpty(),
            )
        }
    }
}

/**
 * 화면에 뿌리는 한 행.
 *
 * RDB 시절 응답에 있던 `menuId`/`programId`/`accessMacAddr`/`evntCont`/`downFileNm`은
 * 저장 시점에 전부 리터럴 null로 하드코딩되어 있어 실제로 값이 들어간 적이 없었다.
 * ES 이관과 함께 화면 컬럼까지 제거했으므로 여기에도 두지 않는다.
 * 나중에 실제로 채워지는 값이 생기면 ES 매핑과 함께 다시 추가할 것.
 */
data class ActionLogSearchItem(
    /** ES 문서 ID(`{partition}-{offset}`). 화면 DataTable의 행 식별자로 쓴다. */
    val actionLogId: String,
    val createDtime: LocalDateTime,
    /** 화면 경로. 화면에는 "화면명"으로 표시된다. */
    val programPath: String?,
    val apiUrl: String?,
    val apiMethod: String?,
    val reqParam: String?,
    val accessIpAddr: String?,
    /** 액션을 수행한 사용자 ID. RDB 시절 `creator`/`userId` 두 필드가 같은 값이었다. */
    val userId: String?,
    val userNm: String?,
    val deptCd: String?,
    val deptNm: String?,
)
