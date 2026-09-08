package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import java.time.OffsetDateTime

/**
 * ES에 색인되는 문서 형태. 필드명은 이관 대상인 RDB `csy_action_log` 컬럼명을 그대로 따른다.
 * null 필드는 아예 보내지 않는다(ES에서 없는 것과 null은 같게 취급된다).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ActionLogDocument(
    // 전역 Jackson 설정(write-dates-as-timestamps)에 따라 숫자로 나가면, ES가 그 값을 epoch 밀리초로 읽어
    // 1970년으로 색인된다. 에러 없이 조용히 틀리므로 이 필드만은 항상 문자열로 못박는다.
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JsonProperty("create_dtime") val createDtime: OffsetDateTime,
    @JsonProperty("trace_id") val traceId: String?,
    @JsonProperty("program_path") val programPath: String,
    @JsonProperty("api_url") val apiUrl: String,
    @JsonProperty("api_method") val apiMethod: String,
    @JsonProperty("req_param") val reqParam: String?,
    @JsonProperty("access_ip_addr") val accessIpAddr: String?,
    @JsonProperty("creator") val creator: String,
    @JsonProperty("user_nm") val userNm: String,
    @JsonProperty("dept_cd") val deptCd: String?,
    @JsonProperty("dept_nm") val deptNm: String?,
) {
    companion object {
        fun from(actionLog: EnrichedActionLog): ActionLogDocument {
            val event = actionLog.event
            return ActionLogDocument(
                // ES의 date는 내부적으로 epoch로 저장하므로, 오프셋 없이 보내면 UTC로 해석되어 9시간 어긋난다.
                // 해석 기준은 ActionLogEvent.EVENT_ZONE 한 곳에서만 관리한다.
                createDtime = event.timestamp.atZone(ActionLogEvent.EVENT_ZONE).toOffsetDateTime(),
                traceId = event.traceId,
                programPath = event.pageUrl,
                apiUrl = event.requestUrl,
                apiMethod = event.apiMethod,
                reqParam = event.reqParam,
                // bo-gateway는 IP를 못 구하면 빈 문자열을 보내는데, ES의 ip 타입은 빈 문자열을 거부한다.
                accessIpAddr = event.accessIpAddr?.takeIf { it.isNotBlank() },
                creator = event.reqUser,
                userNm = actionLog.userNm,
                deptCd = actionLog.deptCd,
                deptNm = actionLog.deptNm,
            )
        }
    }
}
