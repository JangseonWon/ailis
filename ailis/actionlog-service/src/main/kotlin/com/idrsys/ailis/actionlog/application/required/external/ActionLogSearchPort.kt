package com.idrsys.ailis.actionlog.application.required.external

import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchPage
import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchParam

/** 색인된 액션로그를 조회한다. 색인(ActionLogIndexPort)과 방향이 반대라 포트를 나눈다. */
interface ActionLogSearchPort {

    suspend fun search(param: ActionLogSearchParam, page: Int, size: Int): ActionLogSearchPage
}
