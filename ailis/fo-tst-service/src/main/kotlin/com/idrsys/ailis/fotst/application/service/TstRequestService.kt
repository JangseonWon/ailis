package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestConfirmCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestUpdateCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemSummaryResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstRequestDetailResponse
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.patient.FoPatientCustomRepository
import com.idrsys.ailis.fotst.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.fotst.application.required.repository.patientHst.PatientHstRepository
import com.idrsys.ailis.fotst.application.required.repository.rbsRefItem.RbsRefItemRepository
import com.idrsys.ailis.fotst.application.required.repository.rbsSpcm.RbsSpcmRepository
import com.idrsys.ailis.fotst.application.required.repository.rbsTstItem.RbsTstItemRepository
import com.idrsys.ailis.fotst.application.required.repository.refItemHst.RefItemHstRepository
import com.idrsys.ailis.fotst.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.fotst.application.required.repository.spcmHst.SpcmHstRepository
import com.idrsys.ailis.fotst.application.required.repository.tstItemCustom.TstItemCustomRepository
import com.idrsys.ailis.fotst.application.required.repository.tstItemHst.TstItemHstRepository
import com.idrsys.ailis.fotst.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.fotst.application.usecase.LimsSendRuleUseCase
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import com.idrsys.ailis.fotst.domain.model.Patient
import com.idrsys.ailis.fotst.domain.model.PatientHst
import com.idrsys.ailis.fotst.domain.model.RbsRefItem
import com.idrsys.ailis.fotst.domain.model.RbsSpcm
import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import com.idrsys.ailis.fotst.domain.model.RefItemHst
import com.idrsys.ailis.fotst.domain.model.isAllConfirmed
import com.idrsys.ailis.fotst.domain.model.SpcmHst
import com.idrsys.ailis.fotst.domain.model.TstItemHst
import com.idrsys.ailis.fotst.domain.model.TstTrn
import com.idrsys.web.exception.UserDefinedException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class TstRequestService(
    private val patientRepository: PatientRepository,
    private val rbsTstItemRepository: RbsTstItemRepository,
    private val rbsSpcmRepository: RbsSpcmRepository,
    private val rbsRefItemRepository: RbsRefItemRepository,
    private val patientHstRepository: PatientHstRepository,
    private val tstItemHstRepository: TstItemHstRepository,
    private val spcmHstRepository: SpcmHstRepository,
    private val refItemHstRepository: RefItemHstRepository,
    private val tstTrnRepository: TstTrnRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val foPatientCustomRepository: FoPatientCustomRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val tstItemTatApplyService: TstItemTatApplyService,
    private val limsSendRuleUseCase: LimsSendRuleUseCase,
) : TstRequestUseCase {

    @Transactional
    override suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse {
        val now = LocalDateTime.now()

        // 1. Patient 저장
        val patient = patientRepository.save(
            Patient(
                patientId = null,
                tstReqDt = command.tstReqDt,
                tstReqNo = command.tstReqNo,
                tstReqPathCd = command.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = command.tstReqStatCd,
                patNm = command.patNm,
                patRrn1 = command.patRrn1,
                patRrn2 = null,
                patGenderCd = command.patGenderCd,
                patBday = command.patBday,
                patAge = command.patAge,
                patEmail = command.patEmail,
                directAcctCd = command.directAcctCd,
                directAcctBar = command.directAcctBar,
                custCd = command.custCd,
                hospChartNo = command.hospChartNo,
                memo = command.memo,
                reportLanCd = command.reportLanCd,
                remark = command.remark,
                reqRegYn = command.reqRegYn,
                agmtRegYn = command.agmtRegYn,
                mediSbjtNm = command.mediSbjtNm,
                drNm = command.drNm,
                sikRoom = command.sikRoom,
                spcmTakeDt = command.spcmTakeDt,
                spcmCnt = command.spcmCnt,
                atchFileGrupId = null,
                useYn = true,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
        )

        // 2. 검사항목 저장 (수가 계산 포함)
        val tstItems = (command.tstItems ?: emptyList()).map { itemCmd ->
            RbsTstItem(
                tstItemId = null,
                tstReqDt = command.tstReqDt,
                tstReqNo = command.tstReqNo,
                tstCd = itemCmd.tstCd,
                tstReqPathCd = command.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = itemCmd.tstReqStatCd ?: command.tstReqStatCd,
                spcmCd = itemCmd.spcmCd,
                awbCom = itemCmd.awbCom,
                awbNo = itemCmd.awbNo,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
        }

        if (tstItems.isNotEmpty()) {
            tstItemCustomRepository.fetchAndApplyCharges(tstItems, command.custCd, command.tstReqDt)
            tstItemTatApplyService.applyTatDt(tstItems, command.tstReqDt)
            rbsTstItemRepository.saveAll(tstItems)
        }

        // 3. 검체 저장
        val spcms = if (!command.specimens.isNullOrEmpty()) {
            command.specimens.map { spcmCmd ->
                RbsSpcm(
                    spcmId = null,
                    tstReqDt = command.tstReqDt,
                    tstReqNo = command.tstReqNo,
                    spcmNo = spcmCmd.spcmNo,
                    parentTstReqSpcmId = null,
                    spcmCd = spcmCmd.spcmCd,
                    spcmStatCd = spcmCmd.spcmStatCd,
                    spcmMemo = spcmCmd.spcmMemo,
                    spcmTakeDt = spcmCmd.spcmTakeDt,
                    spcmStrgDtime = spcmCmd.spcmStrgDtime,
                    removeYn = spcmCmd.removeYn,
                    creator = creator,
                    createDtime = now,
                    updater = creator,
                    updateDtime = now
                )
            }
        } else {
            tstItems.mapNotNull { it.spcmCd }.distinct()
                .mapIndexed { index, spcmCd ->
                    RbsSpcm(
                        spcmId = null,
                        tstReqDt = command.tstReqDt,
                        tstReqNo = command.tstReqNo,
                        spcmNo = index + 1,
                        parentTstReqSpcmId = null,
                        spcmCd = spcmCd,
                        spcmStatCd = command.spcmStatCd,
                        spcmMemo = null,
                        spcmTakeDt = command.spcmTakeDt,
                        spcmStrgDtime = null,
                        removeYn = false,
                        creator = creator,
                        createDtime = now,
                        updater = creator,
                        updateDtime = now
                    )
                }
        }

        if (spcms.isNotEmpty()) {
            rbsSpcmRepository.saveAll(spcms)
        }

        // 4. 참고항목 저장 (기존 삭제 후 재삽입)
        rbsRefItemRepository.deleteByRequest(command.tstReqDt, command.tstReqNo)
        val refItems = (command.refItems ?: emptyList()).map { refItemCmd ->
            RbsRefItem(
                refItemId = null,
                tstReqDt = command.tstReqDt,
                tstReqNo = command.tstReqNo,
                refCd = refItemCmd.refCd,
                refCont = refItemCmd.refCont,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
        }
        if (refItems.isNotEmpty()) {
            rbsRefItemRepository.saveAll(refItems)
        }

        // 5. 이력 저장 (항상)
        val patientHst = patientHstRepository.save(
            PatientHst.from(patient, command.hstCd, command.hstMemo, creator, now)
        )

        if (tstItems.isNotEmpty()) {
            tstItemHstRepository.saveAll(
                tstItems.map { TstItemHst.from(it, command.hstCd, command.hstMemo, creator, now) }
            )
        }

        if (spcms.isNotEmpty()) {
            spcmHstRepository.saveAll(
                spcms.map { SpcmHst.from(it, command.hstCd, command.hstMemo, creator, now) }
            )
        }

        if (refItems.isNotEmpty()) {
            refItemHstRepository.saveAll(
                refItems.map { RefItemHst.from(it, command.hstCd, command.hstMemo, creator, now) }
            )
        }

        tstTrnRepository.save(
            TstTrn(
                tstTrnId = null,
                tstReqDt = command.tstReqDt,
                tstReqNo = command.tstReqNo,
                tstReqStatCd = command.tstReqStatCd,
                patientHstId = patientHst.patientHstId!!,
                creator = creator,
                createDtime = now
            )
        )

        return TstRequestSaveResponse(
            patientId = patient.patientId!!,
            tstReqDt = command.tstReqDt,
            tstReqNo = command.tstReqNo
        )
    }

    @Transactional
    override suspend fun saveFoTstRequest(
        command: FoTstRequestSaveCommand,
        directAcctCd: String,
        creator: String,
        frgnAcctYn: Boolean
    ): TstRequestSaveResponse {
        val custInfo = salesServicePort.getCustList(custCds = listOf(directAcctCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${directAcctCd})의 영업소코드를 찾을 수 없습니다.")

        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        val tstReqNo = reqNoMstRepository.getNextTstReqNo(command.tstReqDt, branchBcd)

        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = directAcctCd,
            tstReqDt = command.tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = "RITP_HPWB",
            tstReqDivCd = command.tstReqDivCd,
            tstReqStatCd = command.tstReqStatCd,
            patNm = command.patNm,
            patRrn1 = command.patRrn1,
            patGenderCd = command.patGenderCd,
            patBday = command.patBday,
            patAge = command.patAge,
            hospChartNo = command.hospChartNo,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = command.mediSbjtNm,
            drNm = command.drNm,
            sikRoom = command.sikRoom,
            spcmTakeDt = command.spcmTakeDt,
            spcmCnt = command.spcmCnt,
            spcmStatCd = "SPCM_ST_S00",
            remark = command.remark,
            tstItems = command.tstItems,
            refItems = command.refItems,
            hstCd = "HST_C",
            hstMemo = "대고객_국내_의뢰등록",
        )

        if (frgnAcctYn) {
            limsSendRuleUseCase.validateAndThrow(saveCommand)
        }

        return saveTstRequest(saveCommand, creator)
    }

    override suspend fun getPatientPage(searchParam: FoPatientSearchParam, pageable: Pageable): Page<FoPatientListResponse> {
        val total = foPatientCustomRepository.countPatients(searchParam)
        val patients = foPatientCustomRepository.findPatients(searchParam, pageable)

        val custCds = patients.flatMap { listOf(it.custCd, it.directAcctCd) }.distinct()
        val custMap = if (custCds.isNotEmpty()) {
            salesServicePort.getCustList(custCds = custCds)?.associateBy { it.custCd } ?: emptyMap()
        } else {
            emptyMap()
        }

        val responses = patients.map { info ->
            val custInfo = custMap[info.custCd]
            val directAcctInfo = custMap[info.directAcctCd]
            FoPatientListResponse(
                patientId = info.patientId,
                tstReqDt = info.tstReqDt,
                tstReqNo = info.tstReqNo,
                patBday = info.patBday,
                patNm = info.patNm,
                hospChartNo = info.hospChartNo,
                tstReqStatCd = info.tstReqStatCd,
                directAcctCd = info.directAcctCd,
                directAcctNm = directAcctInfo?.custNm,
                custCd = info.custCd,
                custNm = custInfo?.custNm,
                patAge = info.patAge,
                patGenderCd = info.patGenderCd,
                bzoffiCd = custInfo?.bzoffiCd,
                bzoffiNm = null,
            )
        }

        return PageImpl(responses, pageable, total)
    }

    @Transactional
    override suspend fun updateFoTstRequest(
        patientId: String,
        command: FoTstRequestUpdateCommand,
        updater: String,
    ) {
        val now = LocalDateTime.now()

        // [1] 기존 Patient 조회
        val patient = patientRepository.findById(patientId)
            ?: throw UserDefinedException("PATIENT_NOT_FOUND", "의뢰($patientId)를 찾을 수 없습니다.")

        val existingItemsForUpdateCheck = rbsTstItemRepository.findByRequest(patient.tstReqDt, patient.tstReqNo)
        if (existingItemsForUpdateCheck.any { it.closingCd == "CLCD_Y" }) {
            throw UserDefinedException("PATIENT_BILLING_LOCKED", "청구마감된 의뢰는 수정할 수 없습니다.")
        }

        // [2] Patient 업데이트
        patient.update(command, updater)
        patientRepository.save(patient)

        // [3] 기존 TstItem 삭제 → 재생성
        rbsTstItemRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
        val tstItems = (command.tstItems ?: emptyList()).map { itemCmd ->
            RbsTstItem(
                tstItemId = null,
                tstReqDt = patient.tstReqDt,
                tstReqNo = patient.tstReqNo,
                tstCd = itemCmd.tstCd,
                tstReqPathCd = patient.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = itemCmd.tstReqStatCd ?: patient.tstReqStatCd ?: "RQST_W",
                spcmCd = itemCmd.spcmCd,
                awbCom = itemCmd.awbCom,
                awbNo = itemCmd.awbNo,
                creator = updater,
                createDtime = now,
                updater = updater,
                updateDtime = now,
            )
        }
        if (tstItems.isNotEmpty()) {
            tstItemCustomRepository.fetchAndApplyCharges(tstItems, patient.custCd, patient.tstReqDt)
            tstItemTatApplyService.applyTatDt(tstItems, patient.tstReqDt)
            rbsTstItemRepository.saveAll(tstItems)
        }

        // [4] 기존 Spcm 삭제 → 재생성
        rbsSpcmRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
        val spcms = tstItems.mapNotNull { it.spcmCd }.distinct()
            .mapIndexed { index, spcmCd ->
                RbsSpcm(
                    spcmId = null,
                    tstReqDt = patient.tstReqDt,
                    tstReqNo = patient.tstReqNo,
                    spcmNo = index + 1,
                    parentTstReqSpcmId = null,
                    spcmCd = spcmCd,
                    spcmStatCd = "SPCM_ST_S00",
                    spcmMemo = null,
                    spcmTakeDt = command.spcmTakeDt,
                    spcmStrgDtime = null,
                    removeYn = false,
                    creator = updater,
                    createDtime = now,
                    updater = updater,
                    updateDtime = now,
                )
            }
        if (spcms.isNotEmpty()) {
            rbsSpcmRepository.saveAll(spcms)
        }

        // [5] 기존 RefItem 삭제 → 재삽입
        rbsRefItemRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
        val refItems = (command.refItems ?: emptyList()).map { refItemCmd ->
            RbsRefItem(
                refItemId = null,
                tstReqDt = patient.tstReqDt,
                tstReqNo = patient.tstReqNo,
                refCd = refItemCmd.refCd,
                refCont = refItemCmd.refCont,
                creator = updater,
                createDtime = now,
                updater = updater,
                updateDtime = now,
            )
        }
        if (refItems.isNotEmpty()) {
            rbsRefItemRepository.saveAll(refItems)
        }

        // [5-1] items 상태 기반 patient 상태 업데이트
        if (tstItems.isNotEmpty()) {
            val allConfirmed = tstItems.isAllConfirmed()
            val newStatus = if (allConfirmed) "RQST_S" else "RQST_W"
            patient.updateStatus(newStatus, updater, now)
            patientRepository.save(patient)
        }

        // [6] HST INSERT (hst_cd = "HST_M")
        val patientHst = patientHstRepository.save(
            PatientHst.from(patient, "HST_M", "대고객_국내_의뢰수정", updater, now)
        )
        if (tstItems.isNotEmpty()) {
            tstItemHstRepository.saveAll(
                tstItems.map { TstItemHst.from(it, "HST_M", "대고객_국내_의뢰수정", updater, now) }
            )
        }
        if (spcms.isNotEmpty()) {
            spcmHstRepository.saveAll(
                spcms.map { SpcmHst.from(it, "HST_M", "대고객_국내_의뢰수정", updater, now) }
            )
        }
        if (refItems.isNotEmpty()) {
            refItemHstRepository.saveAll(
                refItems.map { RefItemHst.from(it, "HST_M", "대고객_국내_의뢰수정", updater, now) }
            )
        }

        // [7] TstTrn INSERT
        tstTrnRepository.save(
            TstTrn(
                tstTrnId = null,
                tstReqDt = patient.tstReqDt,
                tstReqNo = patient.tstReqNo,
                tstReqStatCd = patient.tstReqStatCd ?: "RQST_S",
                patientHstId = patientHst.patientHstId!!,
                creator = updater,
                createDtime = now,
            )
        )
    }

    @Transactional
    override suspend fun confirmFoTstRequest(
        patientId: String,
        command: FoTstRequestConfirmCommand,
        updater: String,
    ) {
        val now = LocalDateTime.now()

        val patient = patientRepository.findById(patientId)
            ?: throw UserDefinedException("PATIENT_NOT_FOUND", "의뢰($patientId)를 찾을 수 없습니다.")

        val existingItems = rbsTstItemRepository.findByRequest(patient.tstReqDt, patient.tstReqNo)

        if (existingItems.any { it.closingCd == "CLCD_Y" }) {
            throw UserDefinedException("PATIENT_BILLING_LOCKED", "청구마감된 의뢰는 수정할 수 없습니다.")
        }

        // tstItemId 기준으로 매칭 (중복 없는 정확한 식별)
        val commandItemMap = (command.tstItems ?: emptyList()).associateBy { it.tstItemId }
        val targetItems = existingItems.mapNotNull { item ->
            commandItemMap[item.tstItemId]?.let { cmd ->
                item.apply { applyConfirm("RQST_S", cmd.awbCom, cmd.awbNo, updater, now) }
            }
        }

        if (targetItems.isNotEmpty()) {
            rbsTstItemRepository.saveAll(targetItems)
            tstItemHstRepository.saveAll(
                targetItems.map { TstItemHst.from(it, "HST_C", "대고객_국내_의뢰확정", updater, now) }
            )
        }

        // 모든 아이템이 확정 상태이면 patient status도 업데이트
        // (existingItems 객체 참조가 applyConfirm으로 이미 업데이트됨)
        val allConfirmed = existingItems.isAllConfirmed()
        if (allConfirmed) {
            patient.updateStatus("RQST_S", updater, now)
            patientRepository.save(patient)
            val patientHst = patientHstRepository.save(
                PatientHst.from(patient, "HST_C", "대고객_국내_의뢰확정", updater, now)
            )
            tstTrnRepository.save(
                TstTrn(
                    tstTrnId = null,
                    tstReqDt = patient.tstReqDt,
                    tstReqNo = patient.tstReqNo,
                    tstReqStatCd = "RQST_S",
                    patientHstId = patientHst.patientHstId!!,
                    creator = updater,
                    createDtime = now,
                )
            )
        }
    }

    override suspend fun getTstItemList(searchParam: FoTstItemSearchParam): List<FoTstItemListResponse> {
        val items = foPatientCustomRepository.findTstItems(searchParam)

        return items.map { info ->
            FoTstItemListResponse(
                tstItemId = info.tstItemId,
                patientId = info.patientId,
                tstReqDt = info.tstReqDt,
                tstReqNo = info.tstReqNo,
                tstCd = info.tstCd,
                tstNm = info.tstNm,
                spcmCd = info.spcmCd,
                spcmNm = info.spcmNm,
                awbCom = info.awbCom,
                awbNo = info.awbNo,
                patNm = info.patNm,
                patBday = info.patBday,
                tstReqStatCd = info.tstReqStatCd,
                directAcctCd = info.directAcctCd,
                custCd = info.custCd,
            )
        }
    }

    override suspend fun getTstItemSummary(searchParam: FoTstItemSearchParam): FoTstItemSummaryResponse {
        val counts = foPatientCustomRepository.countTstItemsByStatus(searchParam)
        return FoTstItemSummaryResponse(
            total = counts["total"] ?: 0L,
            pendingApproval = counts["pendingApproval"] ?: 0L,
            approval = counts["approval"] ?: 0L,
            inProgress = counts["inProgress"] ?: 0L,
            completed = counts["completed"] ?: 0L,
        )
    }

    @Transactional
    override suspend fun deleteFoTstRequests(patientIds: List<String>, updater: String) {
        val now = LocalDateTime.now()
        patientIds.forEach { patientId ->
            val patient = patientRepository.findById(patientId)
                ?: throw UserDefinedException("PATIENT_NOT_FOUND", "의뢰($patientId)를 찾을 수 없습니다.")

            val existingItems = rbsTstItemRepository.findByRequest(patient.tstReqDt, patient.tstReqNo)

            if (existingItems.any { it.closingCd == "CLCD_Y" }) {
                throw UserDefinedException("PATIENT_DELETE_LOCKED", "청구마감된 항목이 있는 의뢰는 삭제할 수 없습니다.")
            }
            if (patient.tstReqStatCd in listOf("RQST_F", "RQST_C")) {
                throw UserDefinedException("PATIENT_DELETE_LOCKED", "삭제할 수 없는 상태의 의뢰입니다. (${patient.tstReqStatCd})")
            }
            val existingSpcms = rbsSpcmRepository.findByRequest(patient.tstReqDt, patient.tstReqNo)
            val existingRefItems = rbsRefItemRepository.findByRequest(patient.tstReqDt, patient.tstReqNo)

            // 이력 저장 (삭제 전)
            patientHstRepository.save(PatientHst.from(patient, "HST_D", "의뢰삭제", updater, now))
            if (existingItems.isNotEmpty()) {
                tstItemHstRepository.saveAll(existingItems.map { TstItemHst.from(it, "HST_D", "의뢰삭제", updater, now) })
            }
            if (existingSpcms.isNotEmpty()) {
                spcmHstRepository.saveAll(existingSpcms.map { SpcmHst.from(it, "HST_D", "의뢰삭제", updater, now) })
            }
            if (existingRefItems.isNotEmpty()) {
                refItemHstRepository.saveAll(existingRefItems.map { RefItemHst.from(it, "HST_D", "의뢰삭제", updater, now) })
            }

            // 메인 테이블 삭제
            rbsRefItemRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
            rbsTstItemRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
            rbsSpcmRepository.deleteByRequest(patient.tstReqDt, patient.tstReqNo)
            patientRepository.deleteById(patientId)
        }
    }

    @Transactional
    override suspend fun deleteFoTstItems(tstItemIds: List<String>, updater: String) {
        val now = LocalDateTime.now()
        val items = rbsTstItemRepository.findByIds(tstItemIds)

        if (items.isEmpty()) {
            throw UserDefinedException("ITEM_NOT_FOUND", "삭제할 검사항목을 찾을 수 없습니다.")
        }

        items.forEach { item ->
            if (item.closingCd == "CLCD_Y" || item.tstReqStatCd in listOf("RQST_F", "RQST_C")) {
                throw UserDefinedException("ITEM_DELETE_LOCKED", "삭제할 수 없는 상태의 검사항목입니다. (${item.tstReqStatCd})")
            }
        }

        tstItemHstRepository.saveAll(items.map { TstItemHst.from(it, "HST_D", "아이템삭제", updater, now) })
        rbsTstItemRepository.deleteByIds(tstItemIds)

        // 삭제 후 남은 항목이 모두 확정이면 의뢰 상태도 확정으로 승격 (confirmFoTstRequest와 동일 규칙)
        items.map { it.tstReqDt to it.tstReqNo }.distinct().forEach { (tstReqDt, tstReqNo) ->
            val remainingItems = rbsTstItemRepository.findByRequest(tstReqDt, tstReqNo)
            if (!remainingItems.isAllConfirmed()) return@forEach

            val patient = patientRepository.findByRequest(tstReqDt, tstReqNo) ?: return@forEach
            if (patient.tstReqStatCd == "RQST_S") return@forEach

            patient.updateStatus("RQST_S", updater, now)
            patientRepository.save(patient)
            val patientHst = patientHstRepository.save(
                PatientHst.from(patient, "HST_C", "아이템삭제_의뢰확정", updater, now)
            )
            tstTrnRepository.save(
                TstTrn(
                    tstTrnId = null,
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstReqStatCd = "RQST_S",
                    patientHstId = patientHst.patientHstId!!,
                    creator = updater,
                    createDtime = now,
                )
            )
        }
    }

    override suspend fun getFoTstRequestDetail(patientId: String): FoTstRequestDetailResponse {
        val patient = patientRepository.findById(patientId)
            ?: throw UserDefinedException("PATIENT_NOT_FOUND", "의뢰($patientId)를 찾을 수 없습니다.")

        val tstItems = foPatientCustomRepository.findTstItemDetails(patient.tstReqDt, patient.tstReqNo)
        val refItems = foPatientCustomRepository.findRefItemDetails(patient.tstReqDt, patient.tstReqNo)

        val custNm = salesServicePort.getCustList(custCds = listOf(patient.custCd))
            ?.firstOrNull()?.custNm

        return FoTstRequestDetailResponse(
            patientId = patient.patientId!!,
            tstReqDt = patient.tstReqDt,
            tstReqNo = patient.tstReqNo,
            custNm = custNm,
            tstReqDivCd = patient.tstReqDivCd,
            tstReqStatCd = patient.tstReqStatCd,
            patNm = patient.patNm,
            patBday = patient.patBday,
            patAge = patient.patAge,
            patGenderCd = patient.patGenderCd,
            hospChartNo = patient.hospChartNo,
            mediSbjtNm = patient.mediSbjtNm,
            drNm = patient.drNm,
            sikRoom = patient.sikRoom,
            spcmTakeDt = patient.spcmTakeDt,
            spcmCnt = patient.spcmCnt,
            reportLanCd = patient.reportLanCd,
            remark = patient.remark,
            tstItems = tstItems.map {
                FoTstRequestDetailResponse.TstItemDetailDto(
                    tstItemId = it.tstItemId,
                    tstCd = it.tstCd,
                    tstNm = it.tstNm,
                    spcmCd = it.spcmCd,
                    spcmNm = it.spcmNm,
                    awbCom = it.awbCom,
                    awbNo = it.awbNo,
                    creator = it.creator,
                    createDtime = it.createDtime,
                )
            },
            refItems = refItems.map {
                FoTstRequestDetailResponse.RefItemDetailDto(
                    refCd = it.refCd,
                    refNm = it.refNm,
                    refEngNm = it.refEngNm,
                    refCont = it.refCont,
                    estlYn = false,
                )
            },
        )
    }
}
