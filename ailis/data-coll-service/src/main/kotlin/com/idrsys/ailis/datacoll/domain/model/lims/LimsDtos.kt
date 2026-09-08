package com.idrsys.ailis.datacoll.domain.model.lims

import java.time.LocalDate

/**
 * req-service inner API로부터 받은 LIMS 전송 대상 검사항목 정보
 */
data class LimsDraftItemInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstReqStatCd: String?,    // RQST_S: 접수, RQST_C: 취소 → cancel 필드 결정
    val limsTatDt: LocalDate?,
    val tstNm: String?,
    val spcmNm: String?,
    val custCd: String,
    val directAcctCd: String?,
    val directAcctBar: String?,
    val patNm: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val spcmTakeDt: LocalDate?,
    val remark: String?,
    val memo: String?,
    val refItems: List<RefItemDto>
)

data class RefItemDto(
    val refCd: String,
    val refCont: String?
)

/**
 * LIMS API PUT /requests 에 전송할 요청 DTO
 */
data class LimsRequestDto(
    val sample: Long,
    val service: String,
    val date_request: String,
    val date_start: String,
    val date_due: String?,
    val date_sampling: String?,
    val customer_code: String,
    val customer_name: String?,
    val birth: String?,
    val sample_type: String?,
    val sex: String?,
    val mrn: String?,
    val age: Int?,
    val tat: Int?,
    val barcode: String,
    val resample: Boolean,
    val service_name: String?,
    val patient_name: String?,
    val customer_code2: String? = null,
    val customer_name2: String? = null,
    val customer_dept_name: String?,
    val customer_reg_no: String? = null,
    val ward: String?,
    val physician: String?,
    val remark: String?,
    val request_info: List<RequestInfoDto>,
    val cancel: Boolean = false,
    val delete: Boolean = false,
    val info: String?,
    val account_category: String? = null,
    val accounting_code: String? = null,
    val resample_origin: String?
)

data class RequestInfoDto(
    val code: String,
    val value: String?,
    val desc: String? = null
)

data class NullFieldInfo(
    val field: String,
    val label: String
)

/**
 * 배치 Writer로 전달되는 LIMS 전송 커맨드 (tstItemId + LIMS DTO 포함)
 * nullFields: 필수 필드 중 null인 항목 목록 (있으면 전송 skip → LACD_FAIL)
 * ruleError: 전송 규칙 자체 오류 (미등록 등) — nullFields보다 우선 처리
 */
data class LimsRequestCommand(
    val tstItemId: String,
    val dto: LimsRequestDto,
    val directAcctCd: String? = null,
    val nullFields: List<NullFieldInfo> = emptyList(),
    val ruleError: String? = null
)

/**
 * LIMS 전송 규칙 (tst_cd 단위, 배치 실행 시 캐시)
 */
data class LimsSendRule(
    val tstCd: String,
    val useYn: Boolean,
    val requiredFields: List<LimsSendFieldDef>
)

data class LimsSendFieldDef(
    val fieldCd: String,
    val fieldNm: String,
    val sourceColumn: String?,
    val requiredYn: Boolean = true
)

/**
 * req-service inner API로 전송할 LIMS 전송 실패 로그 저장 커맨드
 */
data class LimsFailLogSaveCommand(
    val tstItemId: String,
    val tstReqDt: java.time.LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val sendJson: String,
    val errorResponse: String?,
    val httpStatus: Int?,
    val nullFields: String?
)

/**
 * req-service inner API로 전송할 LIMS 적용 코드 업데이트 커맨드
 */
data class LimsApplyUpdateCommand(
    val updates: List<LimsApplyItem>
)

data class LimsApplyItem(
    val tstItemId: String,
    val limsApplyCd: String
)

/**
 * LIMS 재전송 요청 아이템 (req-service → data-coll-service inner API)
 */
data class LimsFailRetryItem(
    val tstItemId: String
)

/**
 * LIMS 재전송 결과 (data-coll-service → req-service)
 */
data class LimsRetryResult(
    val success: Boolean,
    val errorResponse: String?,
    val httpStatus: Int?
)
