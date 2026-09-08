package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgRegisterCommand
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgUpdateCommand
import com.idrsys.ailis.req.application.dto.request.inner.SalesApprInfoCreateRequest
import com.idrsys.ailis.req.application.dto.response.AmtChgDetailResponse
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import com.idrsys.ailis.req.application.dto.response.ApprovalLineResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.amtChg.AmtChgCustomRepository
import com.idrsys.ailis.req.application.required.repository.amtChg.AmtChgRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.application.usecase.AmtChgUseCase
import com.idrsys.ailis.req.domain.enums.AmtChgType
import com.idrsys.ailis.req.domain.enums.ApprovalDocType
import com.idrsys.ailis.req.domain.enums.ApprovalLevel
import com.idrsys.ailis.req.domain.enums.ApprovalLineStatus
import com.idrsys.ailis.req.domain.enums.ApprovalStatus
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.domain.model.AmtChg
import com.idrsys.ailis.req.domain.model.TstItemHst
import com.idrsys.ailis.req.shared.mapper.AmtChgMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class AmtChgService(
    private val amtChgRepository: AmtChgRepository,
    private val amtChgCustomRepository: AmtChgCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val tstItemHstRepository: TstItemHstRepository,
    private val amtChgMapper: AmtChgMapper,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort
) : AmtChgUseCase {

    override suspend fun getAmtChgPage(
        searchParam: AmtChgSearchParam,
        pageable: Pageable,
        userId: String,
        userRoles: List<String>
    ): Page<AmtChgListResponse> {
        val finalSearchParam = enrichSearchParam(searchParam)

        // 내 결재 필터용 appr_info_no 목록 조회 (시검/취소 모두 포함)
        val myApprovalInfoNos = if (searchParam.myApproval) {
            salesServicePort.findMyApprovalInfoNos(
                userId,
                listOf(ApprovalDocType.EXAM_TEST.code, ApprovalDocType.CANCEL.code)
            )
        } else {
            null
        }

        val total = amtChgCustomRepository.countAmtChgs(finalSearchParam, userId, myApprovalInfoNos)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val amtChgList = amtChgCustomRepository.findAmtChgList(finalSearchParam, pageable, userId, myApprovalInfoNos)
        val enrichedList = enrichAmtChgInfoList(amtChgList)

        // 현재 결재자 userId 일괄 조회 (IN_PROGRESS 건만)
        val approverUserIdMap: Map<String, String?> = enrichedList
            .filter { it.lastApprStatCd == ApprovalStatus.IN_PROGRESS.code && it.apprInfoNo != null && it.currApprSeq != null }
            .associate { info ->
                info.amtChgId to salesServicePort.findApproverByApprInfoNoAndSeq(info.apprInfoNo!!, info.currApprSeq!!)
            }

        // 결재자 정보 일괄 조회 (이름 + 직책)
        val approverUserIds = approverUserIdMap.values.filterNotNull().distinct()
        val approverUserMap = if (approverUserIds.isNotEmpty()) {
            (baseServicePort.getUsersByIds(approverUserIds) ?: emptyList()).associateBy { it.userId }
        } else emptyMap()
        val jbpoCodeMap = if (approverUserIds.isNotEmpty()) {
            (baseServicePort.getChildrenSystemCodes(listOf("JP")) ?: emptyMap())["JP"]
                ?.associate { it.cd to it.cdNm } ?: emptyMap()
        } else emptyMap()

        // 권한 플래그 계산을 위한 사용자 정보 조회
        val currentUser = baseServicePort.getUser(userId)
        val userJbpoCd = currentUser?.jbpoCd ?: "JP_TM"

        return PageImpl(
            enrichedList.map(amtChgMapper::toListResponse).map { response ->
                val info = enrichedList.first { it.amtChgId == response.amtChgId }
                val approverUserId = approverUserIdMap[info.amtChgId]
                response.copy(
                    custNm = info.custNm,
                    directCustNm = info.directCustNm,
                    demandCharge = info.demandCharge,
                    priceChangeNm = info.priceChangeNm,
                    lastApprStatNm = info.lastApprStatNm,
                    apprLvlNm = info.apprLvlNm,
                    creatorNm = info.creatorNm,
                    currApproverNm = approverUserId?.let { uid ->
                        approverUserMap[uid]?.jbpoCd?.let { jbpoCodeMap[it] }
                    },
                    canApproveThisItem = info.lastApprStatCd == ApprovalStatus.IN_PROGRESS.code && approverUserId == userId,
                    canDeleteThisItem = calculateCanDeleteThisItem(info, userId, userJbpoCd, userRoles, approverUserId)
                )
            },
            pageable,
            total
        )
    }

    /**
     * 삭제 가능 여부 계산
     * - LAST_T: 등록자 본인만 삭제 가능
     * - LAST_I: 팀원 불가, 팀장 이상은 가능 (단, 현재 결재 순번의 결재자만)
     * - LAST_C: 아무도 삭제 불가
     */
    private suspend fun calculateCanDeleteThisItem(
        info: AmtChgInfo,
        userId: String,
        userJbpoCd: String,
        userRoles: List<String>,
        currentApproverUserId: String? = null
    ): Boolean {
        val superRoles = listOf("RO_BMP", "RO_DPP")
        if (userRoles.any { it in superRoles }) return true

        return when (info.lastApprStatCd) {
            ApprovalStatus.TEMPORARY.code -> {
                // 임시저장: 등록자 본인만 삭제 가능
                info.creator == userId
            }
            ApprovalStatus.IN_PROGRESS.code -> {
                // 결재중: 팀원(JP_TM/JP_PM)은 삭제 불가
                if (userJbpoCd in listOf("JP_TM", "JP_PM")) {
                    false
                } else {
                    // 팀장 이상: 현재 결재 순번의 결재자만 삭제 가능 (사전 조회값 우선 사용)
                    val approver = currentApproverUserId
                        ?: salesServicePort.findApproverByApprInfoNoAndSeq(
                            info.apprInfoNo ?: return false,
                            info.currApprSeq ?: return false
                        )
                    approver == userId
                }
            }
            ApprovalStatus.COMPLETED.code -> {
                // 결재완료: 아무도 삭제 불가
                false
            }
            else -> false
        }
    }

    override suspend fun getAmtChgDetail(amtChgId: String): AmtChgDetailResponse {
        val amtChg = amtChgRepository.findById(amtChgId)
            ?: throw IllegalStateException("시검/취소 정보를 찾을 수 없습니다.")

        val tstNm = amtChgCustomRepository.findTstNmByTstCd(amtChg.tstCd)

        return AmtChgDetailResponse(
            amtChgId = amtChg.amtChgId!!,
            tstReqDt = amtChg.tstReqDt,
            tstReqNo = amtChg.tstReqNo,
            tstCd = amtChg.tstCd,
            tstNm = tstNm,
            beforeChangePrice = amtChg.beforeChangePrice,
            afterChangePrice = amtChg.afterChangePrice,
            priceChangeCd = amtChg.priceChangeCd,
            oldTstReqDt = amtChg.oldTstReqDt,
            oldTstReqNo = amtChg.oldTstReqNo,
            remark = amtChg.remark,
            beforeSupval = amtChg.beforeSupval,
            beforeAddtax = amtChg.beforeAddtax,
            afterSupval = amtChg.afterSupval,
            afterAddtax = amtChg.afterAddtax,
            lastApprStatCd = amtChg.lastApprStatCd,
            creator = amtChg.creator
        )
    }

    @Transactional
    override suspend fun registerAmtChg(command: AmtChgRegisterCommand, userId: String): String {
        val amtChg = AmtChg.create(
            tstReqDt = command.tstReqDt,
            tstReqNo = command.tstReqNo,
            tstCd = command.tstCd,
            beforeChangePrice = command.beforeChangePrice,
            afterChangePrice = command.afterChangePrice,
            priceChangeCd = command.priceChangeCd,
            oldTstReqDt = command.oldTstReqDt,
            oldTstReqNo = command.oldTstReqNo,
            remark = command.remark,
            beforeSupval = command.beforeSupval,
            beforeAddtax = command.beforeAddtax,
            afterSupval = command.afterSupval,
            afterAddtax = command.afterAddtax,
            creator = userId
        )

        return try {
            val saved = amtChgRepository.save(amtChg)
            saved.amtChgId ?: throw IllegalStateException("시검/취소 저장에 실패했습니다.")
        } catch (e: org.springframework.dao.DuplicateKeyException) {
            throw IllegalStateException(
                "해당 의뢰(${command.tstReqDt}, ${command.tstReqNo}, ${command.tstCd})에 대한 시검/취소 신청이 이미 존재합니다."
            )
        }
    }

    @Transactional
    override suspend fun updateAmtChg(amtChgId: String, command: AmtChgUpdateCommand, userId: String) {
        // 1. 조회
        val amtChg = amtChgRepository.findById(amtChgId)
            ?: throw IllegalStateException("시검/취소 정보를 찾을 수 없습니다.")

        // 2. LAST_T 상태가 아니면 수정 불가
        if (amtChg.lastApprStatCd != ApprovalStatus.TEMPORARY.code) {
            throw IllegalStateException("임시저장 상태인 건만 수정할 수 있습니다.")
        }

        // 3. 본인이 등록한 건만 수정 가능
        if (amtChg.creator != userId) {
            throw IllegalStateException("본인이 등록한 건만 수정할 수 있습니다.")
        }

        // 4. 수정 (의뢰 정보는 변경 불가)
        amtChg.update(
            beforeChangePrice = command.beforeChangePrice,
            afterChangePrice = command.afterChangePrice,
            priceChangeCd = command.priceChangeCd,
            oldTstReqDt = command.oldTstReqDt,
            oldTstReqNo = command.oldTstReqNo,
            remark = command.remark,
            beforeSupval = command.beforeSupval,
            beforeAddtax = command.beforeAddtax,
            afterSupval = command.afterSupval,
            afterAddtax = command.afterAddtax,
            updater = userId
        )

        amtChgRepository.save(amtChg)
    }

    @Transactional
    override suspend fun deleteAmtChg(amtChgId: String, userId: String, userRoles: List<String>) {
        // 1. 조회
        val amtChg = amtChgRepository.findById(amtChgId)
            ?: throw IllegalStateException("시검/취소 정보를 찾을 수 없습니다.")

        // 2. 슈퍼 역할(RO_BMP/RO_DPP): 모든 상태 삭제 가능
        val superRoles = listOf("RO_BMP", "RO_DPP")
        if (userRoles.any { it in superRoles }) {
            when (amtChg.lastApprStatCd) {
                ApprovalStatus.TEMPORARY.code -> {
                    amtChgCustomRepository.deleteWithCAS(amtChgId, ApprovalStatus.TEMPORARY.code)
                }
                ApprovalStatus.IN_PROGRESS.code,
                ApprovalStatus.COMPLETED.code -> {
                    amtChg.apprInfoNo?.let { salesServicePort.deleteApprInfoByNo(it) }
                    amtChgCustomRepository.deleteWithCAS(amtChgId, amtChg.lastApprStatCd!!)
                }
            }
            return
        }

        // 3. 상태별 삭제 권한 체크 (일반 역할)
        when (amtChg.lastApprStatCd) {
            ApprovalStatus.TEMPORARY.code -> {
                // LAST_T: 등록자 본인만 삭제 가능
                if (amtChg.creator != userId) {
                    throw IllegalStateException("본인이 등록한 건만 삭제할 수 있습니다.")
                }
                // amt_chg만 삭제
                val deleted = amtChgCustomRepository.deleteWithCAS(amtChgId, ApprovalStatus.TEMPORARY.code)
                if (deleted == 0.toLong()) {
                    throw IllegalStateException("삭제에 실패했습니다. 다른 사용자가 이미 처리했을 수 있습니다.")
                }
            }
            ApprovalStatus.IN_PROGRESS.code -> {
                // LAST_I: 결재권자만 삭제 가능 (등록자 본인 불가)
                if (amtChg.creator == userId) {
                    throw IllegalStateException("본인이 등록한 결재 중인 건은 삭제할 수 없습니다. 결재권자에게 요청하세요.")
                }
                // 결재권자 검증: 현재 결재 순번의 결재자인지 확인
                // 여기서는 간단히 처리 - 실제로는 결재라인 조회 필요
                // TODO: 결재권자 검증 강화

                // amt_chg + appr_info 삭제
                val apprInfoNo = amtChg.apprInfoNo
                    ?: throw IllegalStateException("결재정보가 없습니다.")

                // 1) 결재라인 삭제 (sales-service 호출)
                salesServicePort.deleteApprInfoByNo(apprInfoNo)

                // 2) amt_chg 삭제
                val deleted = amtChgCustomRepository.deleteWithCAS(amtChgId, ApprovalStatus.IN_PROGRESS.code)
                if (deleted == 0.toLong()) {
                    throw IllegalStateException("삭제에 실패했습니다. 다른 사용자가 이미 처리했을 수 있습니다.")
                }
            }
            ApprovalStatus.COMPLETED.code -> {
                throw IllegalStateException("결재완료된 건은 삭제할 수 없습니다.")
            }
            else -> {
                throw IllegalStateException("알 수 없는 상태입니다.")
            }
        }
    }

    @Transactional
    override suspend fun requestApproval(amtChgId: String, userId: String) {
        // 1. 시검/취소 조회
        val amtChg = amtChgRepository.findById(amtChgId)
            ?: throw IllegalStateException("시검/취소 정보를 찾을 수 없습니다.")

        // 2. 임시저장 상태가 아니면 에러
        if (amtChg.lastApprStatCd != ApprovalStatus.TEMPORARY.code) {
            throw IllegalStateException("임시저장 상태인 건만 결재 요청할 수 있습니다.")
        }

        // 3. 중복 체크: 결재 요청(LAST_I) 또는 결재 완료(LAST_C) 상태인 동일 의뢰가 존재하는지 확인
        val existing = amtChgRepository.findByTstReqDtAndTstReqNoAndTstCd(
            amtChg.tstReqDt,
            amtChg.tstReqNo,
            amtChg.tstCd
        )
        // 자기 자신이 아닌 다른 건이 존재하고, 그 건이 LAST_I 또는 LAST_C 상태이면 중복
        if (existing != null && existing.amtChgId != amtChgId &&
            (existing.lastApprStatCd == ApprovalStatus.IN_PROGRESS.code || existing.lastApprStatCd == ApprovalStatus.COMPLETED.code)) {
            throw IllegalStateException("해당 의뢰에 대한 시검/취소 신청이 이미 결재 중이거나 완료되었습니다.")
        }

        // 4. 시검/취소 구분 (priceChangeCd의 etc1 기준)
        val amtChgType = determineAmtChgType(amtChg.priceChangeCd)
            ?: throw IllegalStateException("사유코드가 유효하지 않습니다.")
        val apprDocTypeCd = amtChgType.apprDocType.code

        // 5. 결재선 조회 (시검/취소는 본부장 전결)
        val approvalLines = baseServicePort.getApprovalLine(userId, apprDocTypeCd)
            ?: throw IllegalStateException("결재선을 찾을 수 없습니다.")

        if (approvalLines.isEmpty()) {
            throw IllegalStateException("결재선이 비어있습니다.")
        }

        // 6. 결재정보번호 시퀀스 발급
        val apprInfoNo = salesServicePort.getNextApprInfoNo()

        // 7. 상신자 본인 결재정보 생성 (이력용, 이미 승인완료 상태)
        val submitterApprInfo = SalesApprInfoCreateRequest(
            apprInfoNo = apprInfoNo,
            apprSeq = 0,  // 상신자는 seq=0
            apprDocTypeCd = apprDocTypeCd,
            apprPersonEmpNo = userId,
            apprStatCd = ApprovalLineStatus.COMPLETED.code,  // 이미 승인완료
            creator = userId
        )

        // 8. 나머지 결재선 생성 (대기 상태)
        val apprInfoList = mutableListOf(submitterApprInfo)
        approvalLines.forEach { line ->
            apprInfoList.add(
                SalesApprInfoCreateRequest(
                    apprInfoNo = apprInfoNo,
                    apprSeq = line.apprSeq,
                    apprDocTypeCd = apprDocTypeCd,
                    apprPersonEmpNo = line.apprPersonEmpNo,
                    apprStatCd = ApprovalLineStatus.WAITING.code,
                    creator = userId
                )
            )
        }

        // 9. sales-service로 결재라인 일괄 저장
        salesServicePort.saveApprInfos(apprInfoList)

        // 10. 시검/취소 상태 업데이트 (LAST_T -> LAST_I)
        amtChgCustomRepository.updateToInProgressWithCAS(
            amtChgId = amtChgId,
            apprInfoNo = apprInfoNo,
            currApprSeq = 1,
            apprSubmsEmpNo = userId,
            apprLvlCd = ApprovalLevel.DIVISION_HEAD.code,  // 시검/취소는 본부장 전결
            updater = userId
        )
    }

    /**
     * priceChangeCd의 etc1 값을 기준으로 시검(S)/취소(C) 구분
     */
    private suspend fun determineAmtChgType(priceChangeCd: String?): AmtChgType? {
        if (priceChangeCd.isNullOrBlank()) return null

        // CCRS 공통코드 조회
        val codeMap = baseServicePort.getChildrenSystemCodes(listOf("CCRS"))
            ?: return null

        val ccrsCodes = codeMap["CCRS"] ?: return null

        // priceChangeCd에 해당하는 코드 찾기
        val targetCode = ccrsCodes.find { it.cd == priceChangeCd }
            ?: return null

        // etc1 값으로 AmtChgType 결정
        return AmtChgType.fromCode(targetCode.etc1)
    }

    @Transactional
    override suspend fun approveAmtChg(amtChgId: String, apprMemo: String?, userId: String) {
        // 1. AmtChg 조회
        val amtChg = amtChgRepository.findById(amtChgId)
            ?: throw IllegalStateException("시검/취소 정보를 찾을 수 없습니다.")

        // 2. LAST_I 상태 확인
        if (amtChg.lastApprStatCd != ApprovalStatus.IN_PROGRESS.code) {
            throw IllegalStateException("결재 중인 건만 승인할 수 있습니다.")
        }

        val apprInfoNo = amtChg.apprInfoNo
            ?: throw IllegalStateException("결재정보가 없습니다.")
        val currApprSeq = amtChg.currApprSeq
            ?: throw IllegalStateException("현재 결재순번이 없습니다.")

        // 3. 현재 결재자가 로그인 사용자인지 확인
        val currentApprover = salesServicePort.findApproverByApprInfoNoAndSeq(apprInfoNo, currApprSeq)
        if (currentApprover != userId) {
            throw IllegalStateException("결재 권한이 없습니다.")
        }

        // 4. 현재 결재선 승인 처리 (sales-service 호출)
        salesServicePort.approveApprInfo(apprInfoNo, currApprSeq, apprMemo, userId)

        // 5. 다음 결재자 확인
        val hasNextApprover = salesServicePort.hasNextApprover(apprInfoNo, currApprSeq)

        val rowsUpdated = if (hasNextApprover) {
            // 6. 다음 결재자 있음: incrementApprSeqWithCAS
            amtChgCustomRepository.incrementApprSeqWithCAS(
                amtChgId = amtChgId,
                currentSeq = currApprSeq,
                newSeq = currApprSeq + 1,
                updater = userId
            )
        } else {
            // 7. 마지막 결재자: completeApprovalWithCAS
            val completed = amtChgCustomRepository.completeApprovalWithCAS(
                amtChgId = amtChgId,
                currentSeq = currApprSeq,
                updater = userId
            )

            // 8. 승인 완료 시 rbs_tst_item 업데이트
            if (completed != null && completed > 0) {
                updateTstItemOnApproval(amtChg, userId)
            }

            completed
        }

        if (rowsUpdated == null || rowsUpdated == 0L) {
            throw IllegalStateException("승인 처리에 실패했습니다. 다른 사용자가 이미 처리했을 수 있습니다.")
        }
    }

    /**
     * 승인 완료 시 rbs_tst_item 업데이트
     * - 시검: tst_req_div_cd = 'RQDV_NC'
     * - 취소: tst_req_stat_cd = 'RQST_C'
     * - 공통: demand_charge, supval, addtax, demand_price_update_yn=true
     */
    private suspend fun updateTstItemOnApproval(amtChg: AmtChg, userId: String) {
        // 시검/취소 구분
        val amtChgType = determineAmtChgType(amtChg.priceChangeCd)
            ?: throw IllegalStateException("사유코드가 유효하지 않습니다.")

        val demandCharge = amtChg.afterChangePrice ?: BigDecimal.ZERO
        val supval = amtChg.afterSupval ?: BigDecimal.ZERO
        val addtax = amtChg.afterAddtax ?: BigDecimal.ZERO

        when (amtChgType) {
            AmtChgType.EXAM_TEST -> {
                // 시검: tst_req_div_cd = 'RQDV_NC'
                tstItemCustomRepository.updateForExamTestApproval(
                    tstReqDt = amtChg.tstReqDt,
                    tstReqNo = amtChg.tstReqNo,
                    tstCd = amtChg.tstCd,
                    demandCharge = demandCharge,
                    supval = supval,
                    addtax = addtax,
                    updater = userId
                )
            }
            AmtChgType.CANCEL -> {
                // 취소: tst_req_stat_cd = 'RQST_C'
                tstItemCustomRepository.updateForCancelApproval(
                    tstReqDt = amtChg.tstReqDt,
                    tstReqNo = amtChg.tstReqNo,
                    tstCd = amtChg.tstCd,
                    demandCharge = demandCharge,
                    supval = supval,
                    addtax = addtax,
                    updater = userId
                )
            }
        }

        // 업데이트 후 최신 스냅샷 조회 → TstItemHst 삽입
        val item = tstItemCustomRepository.findTstItemByKey(amtChg.tstReqDt, amtChg.tstReqNo, amtChg.tstCd)
            ?: return
        val now = LocalDateTime.now()
        tstItemHstRepository.save(TstItemHst(
            tstItemHstId = null,
            hstCd = HstCd.MODIFY.code,
            hstMemo = if (amtChgType == AmtChgType.EXAM_TEST) "시검 결재 승인" else "취소 결재 승인",
            worker = userId,
            workDtime = now,
            limsApplyCd = "LACD_DRAFT",
            limsApplyDtime = null,
            tstTatDt = item.tstTatDt,
            tstReqDt = item.tstReqDt,
            tstReqNo = item.tstReqNo,
            tstCd = item.tstCd,
            tstReqPathCd = item.tstReqPathCd,
            tstReqDivCd = item.tstReqDivCd,
            tstReqStatCd = item.tstReqStatCd,
            spcmCd = item.spcmCd,
            emerYn = item.emerYn,
            retstNum = item.retstNum,
            tstStat1Cd = item.tstStat1Cd,
            tstStat2Cd = item.tstStat2Cd,
            tstRstTypeId = item.tstRstTypeId,
            insurePrice = item.insurePrice,
            stndPrice = item.stndPrice,
            crcyCd = item.crcyCd,
            demandCharge = item.demandCharge,
            supval = item.supval,
            addtax = item.addtax,
            demandPriceUpdateYn = item.demandPriceUpdateYn,
            demandPriceUpdateDtime = item.demandPriceUpdateDtime,
            closingCd = item.closingCd,
            closingDtime = item.closingDtime,
            exrtId = item.exrtId,
            closingDemandCharge = item.closingDemandCharge,
            closingSupval = item.closingSupval,
            closingAddtax = item.closingAddtax,
            chargeChangeCd = item.chargeChangeCd,
            closingMemo = item.closingMemo,
            closingUser = item.closingUser,
            creator = userId,
            createDtime = now,
            updater = userId,
            updateDtime = now
        ))
    }

    override suspend fun getApprovalLine(userId: String, apprDocTypeCd: String): List<ApprovalLineResponse> {
        // 1. base-service에서 승인라인 조회
        val approvalLines = baseServicePort.getApprovalLine(userId, apprDocTypeCd) ?: emptyList()

        if (approvalLines.isEmpty()) return emptyList()

        // 2. 승인자 ID 목록으로 사용자 정보 조회
        val userIds = approvalLines.map { it.apprPersonEmpNo }
        val users = baseServicePort.getUsersByIds(userIds) ?: emptyList()
        val userMap = users.associateBy { it.userId }

        // 3. 직책코드 변환을 위한 시스템 코드 조회
        val codeMap = baseServicePort.getChildrenSystemCodes(listOf("JP")) ?: emptyMap()
        val jbpoCodeMap = codeMap["JP"]?.associate { it.cd to it.cdNm } ?: emptyMap()

        // 4. 응답 조합
        return approvalLines.map { line ->
            val user = userMap[line.apprPersonEmpNo]
            ApprovalLineResponse(
                apprSeq = line.apprSeq,
                apprPersonEmpNo = line.apprPersonEmpNo,
                deptNm = user?.dept?.deptNm,
                userNm = user?.userNm ?: line.apprPersonEmpNo,
                jbpoNm = user?.jbpoCd?.let { jbpoCodeMap[it] }
            )
        }
    }

    private suspend fun enrichSearchParam(searchParam: AmtChgSearchParam): AmtChgSearchParam {
        var directCds = emptyList<String>()
        var custCds = emptyList<String>()
        var creators = emptyList<String>()

        // 직접거래처 자동완성 검색
        if (!searchParam.directCdNm.isNullOrBlank()) {
            directCds = (salesServicePort.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 재수탁거래처 자동완성 검색
        if (!searchParam.custCdNm.isNullOrBlank()) {
            val custResponses = salesServicePort.getCustList(
                custCdNm = searchParam.custCdNm
            ) ?: emptyList()
            custCds = custResponses.map { it.custCd }.distinct()
        }

        // 등록자 자동완성 검색
        if (!searchParam.creatorIdNm.isNullOrBlank()) {
            val userResponses = baseServicePort.getUserAutoCompleteList(
                creatorNm = searchParam.creatorIdNm
            ) ?: emptyList()
            creators = userResponses.mapNotNull { it.userId }.distinct()
        }

        return if (directCds.isEmpty() && custCds.isEmpty() && creators.isEmpty()) {
            searchParam
        } else {
            searchParam.copy(
                directCds = directCds,
                custCds = custCds,
                creators = creators
            )
        }
    }

    private suspend fun enrichAmtChgInfoList(amtChgList: List<AmtChgInfo>): List<AmtChgInfo> {
        if (amtChgList.isEmpty()) return emptyList()

        // 1. custNm, directCustNm enrichment
        val allCustCds = (amtChgList.mapNotNull { it.custCd } +
                amtChgList.mapNotNull { it.directAcctCd }).distinct()
        val custMap = if (allCustCds.isNotEmpty()) {
            (salesServicePort.getCustList(custCds = allCustCds) ?: emptyList())
                .associate { it.custCd to it.custNm }
        } else {
            emptyMap()
        }

        // 2. demandCharge enrichment (고객수가)
        val custCdTstCdPairs = amtChgList
            .filter { it.custCd != null }
            .map { it.custCd!! to it.tstCd }
            .distinct()
        val demandChargeMap = fetchDemandCharges(amtChgList)

        // 3. 공통코드명 변환
        val codeMap = baseServicePort.getChildrenSystemCodes(
            listOf("CCRS", "LAST", "APLV")
        ) ?: emptyMap()
        val priceChangeCodeMap = codeMap["CCRS"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        val lastApprStatCodeMap = codeMap["LAST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        val apprLvlCodeMap = codeMap["APLV"]?.associate { it.cd to it.cdNm } ?: emptyMap()

        // 4. creatorNm enrichment
        val creatorIds = amtChgList.map { it.creator }.distinct()
        val userMap = if (creatorIds.isNotEmpty()) {
            (baseServicePort.getUsersByIds(creatorIds) ?: emptyList())
                .associate { it.userId to it.userNm }
        } else {
            emptyMap()
        }

        // 5. Combine all enrichments
        return amtChgList.map { info ->
            val demandKey = "${info.custCd}:${info.tstCd}"
            val demandCharge = demandChargeMap[demandKey]
                ?: info.stndPrice ?: BigDecimal.ZERO

            info.copy(
                custNm = custMap[info.custCd],
                directCustNm = custMap[info.directAcctCd],
                demandCharge = demandCharge,
                priceChangeNm = info.priceChangeCd?.let { priceChangeCodeMap[it] },
                lastApprStatNm = info.lastApprStatCd?.let { lastApprStatCodeMap[it] },
                apprLvlNm = info.apprLvlCd?.let { apprLvlCodeMap[it] },
                creatorNm = userMap[info.creator]
            )
        }
    }

    private suspend fun fetchDemandCharges(amtChgList: List<AmtChgInfo>): Map<String, BigDecimal> {
        val grouped = amtChgList
            .filter { it.custCd != null }
            .groupBy { it.custCd!! }

        if (grouped.isEmpty()) return emptyMap()

        val result = mutableMapOf<String, BigDecimal>()

        for ((custCd, items) in grouped) {
            val tstCds = items.map { it.tstCd }.distinct()
            val tstReqDts = items.map { it.tstReqDt }
            val minDt = tstReqDts.min()
            val maxDt = tstReqDts.max()

            val charges = try {
                salesServicePort.getCustCharges(
                    custCds = listOf(custCd),
                    tstCds = tstCds,
                    startDt = minDt,
                    endDt = maxDt
                ) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }

            val chargeMap = charges
                .filter { it.tstCd != null && it.specialCharge != null }
                .associate { it.tstCd!! to it.specialCharge!!.toBigDecimal() }

            for (item in items) {
                val key = "${custCd}:${item.tstCd}"
                val specialCharge = chargeMap[item.tstCd]
                if (specialCharge != null && specialCharge > BigDecimal.ZERO) {
                    result[key] = specialCharge
                }
                // else: leave unmapped → caller will fall back to stndPrice
            }
        }

        return result
    }
}
