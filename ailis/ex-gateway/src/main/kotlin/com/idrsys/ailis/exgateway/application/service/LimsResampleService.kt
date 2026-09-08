package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.LimsResampleUpsertCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsResampleCommand
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.application.usecase.LimsResampleUseCase
import com.idrsys.ailis.exgateway.infrastructure.config.LimsProperties
import com.idrsys.ailis.exgateway.shared.util.TstReqDtNoParser
import org.springframework.stereotype.Service

private const val LIMS_UPDATER = "LIMS"

private val logger = io.github.oshai.kotlinlogging.KotlinLogging.logger {}

/**
 * LIMS 리샘플(검체 재채취) 요청을 req-service inner API로 넘기는 얇은 프록시.
 *
 * 검증·저장·멱등 판정은 req-service가 담당한다 (LimsDocumentController와 같은 원칙).
 * - 사유코드 무효 / 검사항목 없음 / 취소된 항목 → req-service가 400으로 응답하고, 그 상태와 메시지를 그대로 LIMS에 돌려준다
 * - 사유코드 목록 조회 실패 → req-service가 500으로 응답. LIMS는 재시도한다
 *
 * 상태 게이트(checkTransmittable: RQST_S/A/R만 허용)는 일부러 적용하지 않는다.
 * 그 게이트는 결과 전송·상태 변경용이고, 재채취 판단은 검사 진행 중(RQST_T, RQST_I 등)에 나오기 때문에
 * 적용하면 정상적인 리샘플 요청이 막힌다. 존재·취소 여부는 req-service가 확인한다.
 *
 * bypassMode 에서는 다른 LIMS API와 마찬가지로 처리 없이 200을 돌려준다.
 */
@Service
class LimsResampleService(
    private val reqServicePort: ReqServicePort,
    private val limsProperties: LimsProperties
) : LimsResampleUseCase {

    override suspend fun requestResample(
        tstReqDtNo: String,
        tstCd: String,
        command: LimsResampleCommand,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] requestResample skip: $tstReqDtNo/$tstCd resampleCd=${command.resampleCd}" }
            return
        }
        // 형식 오류는 IllegalArgumentException → 400 (GlobalExceptionHandler)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)

        reqServicePort.upsertTstResample(
            tstReqDt,
            tstReqNo,
            tstCd,
            LimsResampleUpsertCommand(
                resampleCd = command.resampleCd,
                resampleReqDtime = command.resampleReqDtime,
                memo = command.memo,   // 정규화(공백→null)·길이 검증은 req-service가 한다
                updater = updater.ifBlank { LIMS_UPDATER }
            )
        )
    }
}
