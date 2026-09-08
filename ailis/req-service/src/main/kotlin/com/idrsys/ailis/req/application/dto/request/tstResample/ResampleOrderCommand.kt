package com.idrsys.ailis.req.application.dto.request.tstResample

import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

/**
 * 리샘플 재의뢰 생성 커맨드 (BO [리샘플 의뢰] 팝업 → req-service)
 *
 * 원 의뢰(src*)의 변하지 않는 정보(거래처·환자·검사)는 서버가 DB에서 복사하므로 본문에 담지 않는다.
 * 클라이언트는 채취 정보와 새로 입력받은 참조항목만 보낸다.
 *
 * @property srcTstReqDt  원 의뢰일자
 * @property srcTstReqNo  원 의뢰번호 (7자리)
 * @property tstCd        리샘플 대상 검사코드 (새 의뢰에는 이 검사 하나만 담는다)
 * @property spcmTakeDt   채취일 (필수)
 * @property spcmCnt      검체수 (필수, 1 이상)
 * @property mediSbjtNm   진료과. 없으면 원 의뢰 값 사용
 * @property drNm         의사명. 없으면 원 의뢰 값 사용
 * @property memo         메모 (새 의뢰의 rbs_patient.memo)
 * @property refItems     참조항목 입력값. TA0093 은 서버가 강제 주입하므로 보내도 무시된다
 */
data class ResampleOrderCommand(
    @field:NotNull val srcTstReqDt: LocalDate,
    @field:NotNull val srcTstReqNo: Long,
    @field:NotBlank val tstCd: String,
    @field:NotNull val spcmTakeDt: LocalDate,
    @field:NotNull @field:Min(1) val spcmCnt: Int,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val memo: String? = null,
    val refItems: List<RefItemSaveCommand>? = null,
)
