package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstResampleResponse
import com.idrsys.ailis.req.application.dto.response.toResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.TstResampleInnerRepository
import com.idrsys.ailis.req.application.usecase.TstResampleInnerUseCase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

/**
 * LIMS 리샘플(검체 재채취) 요청 처리.
 *
 * LIMS가 "이 검사항목은 검체를 다시 받아야 한다"고 판단하면 ex-gateway를 거쳐 이 서비스로 들어온다.
 * 여기서 하는 일은 기록만이다. 원 검사항목의 상태(tst_req_stat_cd)는 바꾸지 않는다.
 * 재의뢰(새 의뢰 생성)는 BO/FO 화면에서 사용자가 [리샘플 의뢰] 버튼으로 별도로 진행한다.
 *
 * 처리 케이스
 * - 사유코드 목록을 못 가져옴(base-service 장애)  → 500. 코드가 틀린 게 아니므로 LIMS가 재시도해야 한다.
 * - 사유코드가 RSMP 목록에 없거나 사용중지(use_yn=false) → 400
 * - 검사항목(tst_req_dt, tst_req_no, tst_cd)이 없음  → 400 ("not found" 메시지)
 * - 검사항목이 취소(RQST_C) 상태                    → 400. 취소된 의뢰에 재채취를 걸면 화면에 재의뢰 버튼이 떠서 막는다.
 * - memo 가 500자 초과                              → 400. DB 컬럼 길이(varchar 500)에 걸려 500이 나는 것을 막는다.
 * - memo 가 공백만                                  → null 로 정규화. upsert 의 coalesce 가 기존 메모를 유지하게 한다("메모 없음"이 기존 값을 지우지 않게).
 * - 정상                                            → rbs_tst_resample upsert, tbs_tst_report 행이 없으면 키만으로 생성
 * - 같은 키 재수신                                  → upsert로 덮어씀 (멱등). tbs_tst_report는 이미 있으니 건드리지 않음
 *
 * HTTP 상태는 공용 예외 핸들러(kowebflux-lib)의 매핑을 따른다:
 * IllegalArgumentException → 400, IllegalStateException → 500.
 *
 * tbs_tst_report 행을 보장하는 이유: BO 검사결과보고서와 FO 결과조회 목록이 이 테이블을 기준으로 조회되므로,
 * 행이 없으면 리샘플 요청이 어느 화면에도 보이지 않는다. 있는 행은 손대지 않는다(updater/update_dtime 오염 방지).
 */
@Service
@Transactional
class TstResampleInnerService(
    private val tstResampleInnerRepository: TstResampleInnerRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val tstReportInnerRepository: TstReportInnerRepository,
    private val baseServicePort: BaseServicePort
) : TstResampleInnerUseCase {

    companion object {
        /** 리샘플 사유코드 공통코드 카테고리 (base_scm.csy_system_code.cate_cd) */
        const val RESAMPLE_CATE_CD = "RSMP"

        /** 검사취소 상태코드. 취소된 항목에는 리샘플 요청을 받지 않는다 */
        const val CANCELLED_STATUS_CD = "RQST_C"

        /** rbs_tst_resample.memo 컬럼 길이 (varchar 500) */
        const val MEMO_MAX_LENGTH = 500
    }

    @Transactional(readOnly = true)
    override suspend fun getResample(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstResampleResponse? {
        return tstResampleInnerRepository.findByKey(tstReqDt, tstReqNo, tstCd)?.toResponse()
    }

    override suspend fun upsertResample(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstResampleUpsertCommand
    ): TstResampleResponse {
        // 1. 사유코드 검증. null 은 "코드 목록을 못 가져왔다"이므로 코드 오류(400)와 구분해 500으로 올린다.
        val codesByCate = baseServicePort.getChildrenSystemCodes(listOf(RESAMPLE_CATE_CD))
            ?: throw IllegalStateException("리샘플 사유코드 목록 조회 실패 (base-service)")
        val validCodes = codesByCate[RESAMPLE_CATE_CD].orEmpty().filter { it.useYn }.map { it.cd }
        require(command.resampleCd in validCodes) {
            "유효하지 않은 리샘플 사유코드입니다: ${command.resampleCd}"
        }

        // 2. 검사항목 존재 확인 (상태만 가볍게 조회)
        val itemStatus = tstItemCustomRepository.findTstItemStatusByKey(tstReqDt, tstReqNo, tstCd)
            ?: throw IllegalArgumentException("TstItem not found: $tstReqDt/$tstReqNo/$tstCd")

        // 3. 취소된 항목 거부
        require(itemStatus.tstReqStatCd != CANCELLED_STATUS_CD) {
            "취소된 검사항목에는 리샘플을 요청할 수 없습니다: $tstReqDt/$tstReqNo/$tstCd"
        }

        // 4. memo 정규화·검증. 공백만이면 null(기존 값 유지), 컬럼 길이 초과는 400
        val memo = command.memo?.takeIf { it.isNotBlank() }
        require((memo?.length ?: 0) <= MEMO_MAX_LENGTH) {
            "memo는 ${MEMO_MAX_LENGTH}자를 넘을 수 없습니다: ${memo!!.length}자"
        }

        // 5. 리샘플 요청 upsert (멱등)
        val saved = tstResampleInnerRepository.upsert(tstReqDt, tstReqNo, tstCd, command.copy(memo = memo))

        // 6. 결과 테이블 행 보장. 없을 때만 키로 생성하고, 있으면 건드리지 않는다.
        if (tstReportInnerRepository.findByKey(tstReqDt, tstReqNo, tstCd) == null) {
            tstReportInnerRepository.upsert(
                TstReportUpsertCommand(
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstCd = tstCd,
                    updater = command.updater
                )
            )
        }

        return saved.toResponse()
    }
}
