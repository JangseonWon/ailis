package com.idrsys.ailis.req.application.dto.request.tstResample

import java.time.LocalDateTime

/**
 * LIMS 리샘플(검체 재채취) 요청 upsert 커맨드 (ex-gateway → req-service inner API)
 *
 * 키(tstReqDt, tstReqNo, tstCd)는 경로 변수로 받으므로 본문에는 넣지 않는다.
 *
 * @property resampleCd      리샘플 사유코드. base_scm.csy_system_code cate_cd='RSMP' 중 하나여야 한다.
 * @property resampleReqDtime LIMS가 리샘플을 결정한 일시. 없으면 서버 수신 시각을 쓴다.
 * @property memo            메모 (선택, 최대 500자). 공백만이면 null 로 정규화되어 기존 메모를 유지하고, 500자 초과는 400 이다.
 * @property updater         생성자/수정자 (LIMS 클라이언트 식별자)
 */
data class TstResampleUpsertCommand(
    val resampleCd: String,
    val resampleReqDtime: LocalDateTime? = null,
    val memo: String? = null,
    val updater: String
)
