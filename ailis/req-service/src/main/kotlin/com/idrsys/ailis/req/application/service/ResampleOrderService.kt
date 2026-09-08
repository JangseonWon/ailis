package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstResample.ResampleOrderCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.ResampleOrderRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.TstResampleInnerRepository
import com.idrsys.ailis.req.application.usecase.ResampleOrderUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.shared.util.ResampleOrigin
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

/**
 * 리샘플 재의뢰 생성.
 *
 * LIMS가 재채취를 요청한 검사항목(rbs_tst_resample 행)에 대해, BO 담당자가 팝업에서 채취 정보를
 * 입력하고 확정하면 원 의뢰를 복사한 새 의뢰(B)를 만든다.
 *
 * 케이스별 판정 (400 = IllegalArgumentException, 공용 핸들러 매핑)
 * - 원 의뢰(rbs_patient)가 없다              → 400. 잘못된 키
 * - 원 검사항목(rbs_tst_item)이 없다          → 400
 * - 그 항목에 LIMS 리샘플 요청이 없다         → 400. 화면 버튼은 리샘플 행에만 뜨지만 API 직접 호출을 막는다
 * - 이미 재의뢰가 존재한다                    → 400. 더블클릭·동시 요청 방지. 판정은 목록의 재의뢰완료 파생과 동일 규칙
 * - 영업소/부서 조회 실패                     → UserDefinedException(500). 엑셀 의뢰 등록과 동일 (데이터 설정 문제)
 * - 정상                                      → 자동 채번(엑셀·FO와 같은 규칙) 후 saveTstRequest 위임
 *
 * 조립 규칙
 * - 변하지 않는 정보(거래처·환자·검사·결과지언어·의뢰구분)는 원 의뢰에서 복사. 클라이언트 값을 믿지 않는다
 * - 채취일·검체수·메모는 입력값. 진료과·의사는 입력값이 없으면 원 의뢰 값
 * - 검체코드는 원 항목의 것을 쓰고, 없으면 검사코드의 대표 검체로 폴백 (엑셀 등록과 동일)
 * - TA0093 = 원 의뢰 15자리 접수번호를 서버가 강제 주입. 클라이언트가 보낸 TA0093 은 버린다 (원 의뢰 위조 방지)
 * - directAcctBar 는 복사하지 않는다. 원 검체의 바코드이지 새 의뢰의 것이 아니다
 * - 의뢰경로는 BO 화면 진입이므로 RITP_AILIS (팀 결정: 진입한 쪽 코드 그대로, 신규 코드 없음)
 */
@Service
class ResampleOrderService(
    private val patientCustomRepository: PatientCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val tstResampleInnerRepository: TstResampleInnerRepository,
    private val resampleOrderRepository: ResampleOrderRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val tstRequestUseCase: TstRequestUseCase,
) : ResampleOrderUseCase {

    companion object {
        /** BO 화면 진입 의뢰경로 코드 */
        const val TST_REQ_PATH_CD = "RITP_AILIS"
        const val HST_MEMO = "리샘플의뢰"
    }

    @Transactional
    override suspend fun createResampleOrder(command: ResampleOrderCommand, creator: String): TstRequestSaveResponse {
        // 1. 원 의뢰·항목 확인
        val origin = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(command.srcTstReqDt, command.srcTstReqNo)
            ?: throw IllegalArgumentException("원 의뢰를 찾을 수 없습니다: ${command.srcTstReqDt}/${command.srcTstReqNo}")
        val originItem = tstItemCustomRepository.findTstItemByKey(command.srcTstReqDt, command.srcTstReqNo, command.tstCd)
            ?: throw IllegalArgumentException("원 검사항목을 찾을 수 없습니다: ${command.srcTstReqDt}/${command.srcTstReqNo}/${command.tstCd}")

        // 2. LIMS 리샘플 요청이 있는 항목만 재의뢰할 수 있다
        tstResampleInnerRepository.findByKey(command.srcTstReqDt, command.srcTstReqNo, command.tstCd)
            ?: throw IllegalArgumentException("리샘플 요청이 없는 검사항목입니다: ${command.srcTstReqDt}/${command.srcTstReqNo}/${command.tstCd}")

        // 3. 중복 재의뢰 방지
        val originKey = ResampleOrigin.key(command.srcTstReqDt, command.srcTstReqNo)
        require(!resampleOrderRepository.existsResampleOrder(originKey, command.tstCd)) {
            "이미 리샘플 재의뢰가 등록된 검사항목입니다: $originKey/${command.tstCd}"
        }

        // 4. 자동 채번 (고객 영업소 3자리 + 일자별 순번, 엑셀 의뢰 등록과 동일)
        val custCd = origin.custCd ?: origin.directAcctCd
        val custInfo = salesServicePort.getCustList(custCds = listOf(custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객($custCd)의 영업소코드를 찾을 수 없습니다.")
        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")
        val tstReqDt = LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        // 5. 검체코드: 원 항목 값, 없으면 대표 검체
        val spcmCd = originItem.spcmCd ?: spcmCustomRepository.findRepresentativeSpcmCdByTstCd(command.tstCd)

        // 6. TA0093 강제 주입 (클라이언트 TA0093 은 제거)
        val refItems = command.refItems.orEmpty().filterNot { it.refCd == ResampleOrigin.REF_CD } +
            RefItemSaveCommand(ResampleOrigin.REF_CD, originKey)

        val saveCommand = TstRequestSaveCommand(
            custCd = custCd,
            directAcctCd = origin.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = TST_REQ_PATH_CD,
            tstReqDivCd = requireNotNull(origin.tstReqDivCd) { "원 의뢰에 의뢰구분이 없습니다: $originKey" },
            tstReqStatCd = "RQST_S",
            patNm = requireNotNull(origin.patNm) { "원 의뢰에 수진자명이 없습니다: $originKey" },
            patRrn1 = origin.patRrn1,
            patGenderCd = origin.patGenderCd,
            patBday = origin.patBday,
            patAge = origin.patAge,
            patEmail = origin.patEmail,
            hospChartNo = origin.hospChartNo,
            memo = command.memo,
            reportLanCd = origin.reportLanCd,
            remark = origin.remark,
            mediSbjtNm = command.mediSbjtNm ?: origin.mediSbjtNm,
            drNm = command.drNm ?: origin.drNm,
            sikRoom = origin.sikRoom,
            spcmTakeDt = command.spcmTakeDt,
            spcmCnt = command.spcmCnt,
            tstItems = listOf(TstItemSaveCommand(tstCd = command.tstCd, spcmCd = spcmCd)),
            refItems = refItems,
            hstCd = HstCd.CREATE.code,
            hstMemo = HST_MEMO,
        )
        return tstRequestUseCase.saveTstRequest(saveCommand, creator)
    }
}
