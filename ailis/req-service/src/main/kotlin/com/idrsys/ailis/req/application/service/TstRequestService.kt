package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.*
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmHstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemRepository
import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.domain.model.Patient
import com.idrsys.ailis.req.shared.mapper.*
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Tracks changes during TstRequest save operation to avoid re-querying for history.
 *
 * This tracker captures modifications made during saveTstRequest() so that saveHistories()
 * can create history records without additional database queries.
 *
 * @property patientCreated True if a new Patient was created (needs HST_C)
 * @property patientModified True if an existing Patient was updated (needs HST_M)
 * @property patientEntity The Patient entity after save (for history creation)
 * @property tstItemsInserted List of TstItems that were newly inserted (for INSERT history)
 * @property spcmsInserted List of Spcms that were newly inserted (for INSERT history)
 * @property refItemsChanged List of RefItems that had their refCont changed (for history creation)
 */
private data class TstRequestChangeTracker(
    val patientCreated: Boolean = false,
    val patientModified: Boolean = false,
    val patientEntity: Patient? = null,
    val tstItemsInserted: List<com.idrsys.ailis.req.domain.model.TstItem> = emptyList(),
    val spcmsInserted: List<com.idrsys.ailis.req.domain.model.Spcm> = emptyList(),
    val refItemsChanged: List<RefItemInfo> = emptyList()
) {
    /**
     * Returns true if any changes were made that require history creation.
     */
    fun hasChanges(): Boolean =
        patientCreated ||
        patientModified ||
        tstItemsInserted.isNotEmpty() ||
        spcmsInserted.isNotEmpty() ||
        refItemsChanged.isNotEmpty()
}

@Service
@Transactional(readOnly = false)
class TstRequestService(
    private val patientRepository: PatientRepository,
    private val spcmRepository: SpcmRepository,
    private val tstItemRepository: TstItemRepository,
    private val refItemRepository: RefItemRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val refItemCustomRepository: RefItemCustomRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val patientHstCustomRepository: PatientHstCustomRepository,
    private val tstItemHstCustomRepository: TstItemHstCustomRepository,
    private val spcmHstCustomRepository: SpcmHstCustomRepository,
    private val refItemHstCustomRepository: RefItemHstCustomRepository,
    private val tstTrnCustomRepository: TstTrnCustomRepository,
    private val patientMapper: PatientMapper,
    private val tstItemMapper: TstItemMapper,
    private val refItemMapper: RefItemMapper,
    private val tstRequestMapper: TstRequestMapper,
    private val salesServiceClient: SalesServicePort,
    private val tstServiceClient: TstServicePort,
    private val patientHstRepository: PatientHstRepository,
    private val tstItemHstRepository: TstItemHstRepository,
    private val spcmHstRepository: SpcmHstRepository,
    private val refItemHstRepository: RefItemHstRepository,
    private val tstTrnRepository: TstTrnRepository,
    private val patientHstMapper: PatientHstMapper,
    private val tstItemHstMapper: TstItemHstMapper,
    private val spcmHstMapper: SpcmHstMapper,
    private val refItemHstMapper: RefItemHstMapper,
    private val tstTrnMapper: TstTrnMapper,
    private val tstItemTatApplyService: TstItemTatApplyService
) : TstRequestUseCase {

    override suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse {
        val now = LocalDateTime.now()

        // 1. UPSERT Patient
        val tstReqDt: LocalDate = command.tstReqDt
        val tstReqNo: Long = command.tstReqNo
        val tstReqDivCd: String = command.tstReqDivCd
        val tstReqStatCd: String = command.tstReqStatCd
        val hstCd: String = command.hstCd
        val hstMemo: String? = command.hstMemo
        val patientId: String
        var changeTracker: TstRequestChangeTracker

        val existingPatient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(
            tstReqDt,
            tstReqNo
        )

        if (existingPatient == null) {
            // NEW patient - track creation for history (HST_C)
            val newPatient = patientMapper.toDomain(command, creator, now)
            val savedPatient = patientRepository.save(newPatient)
            patientId = savedPatient.patientId.toString()
            changeTracker = TstRequestChangeTracker(
                patientCreated = true,
                patientEntity = savedPatient
            )
        } else {
            // 채번 충돌 방지: directAcctBar가 다르면 다른 의뢰 (CT 동기화 vs API 채번 충돌)
            if (!command.directAcctBar.isNullOrBlank() &&
                !existingPatient.directAcctBar.isNullOrBlank() &&
                command.directAcctBar != existingPatient.directAcctBar
            ) {
                throw UserDefinedException(
                    "CONFLICT",
                    "채번 충돌: 동일 접수일/번호(${tstReqDt}/${tstReqNo})에 다른 의뢰가 존재합니다. " +
                        "기존=${existingPatient.directAcctBar}, 신규=${command.directAcctBar}"
                )
            }

            // 기존 수진자 - 변화값 체크
            patientId = existingPatient.patientId
            val patientEntity = patientRepository.findById(existingPatient.patientId)
                ?: throw UserDefinedException("DATA_NOT_FOUND", "Patient entity not found: ${existingPatient.patientId}")

            // 변화값 비교
            val hasChanges = existingPatient.tstReqPathCd != command.tstReqPathCd ||
                existingPatient.tstReqDivCd != command.tstReqDivCd ||
                existingPatient.tstReqStatCd != command.tstReqStatCd ||
                existingPatient.patNm != command.patNm ||
                existingPatient.patRrn1 != command.patRrn1 ||
                existingPatient.patGenderCd != command.patGenderCd ||
                existingPatient.patBday != command.patBday ||
                existingPatient.patAge != command.patAge ||
                existingPatient.patEmail != command.patEmail ||
                existingPatient.directAcctCd != command.directAcctCd ||
                existingPatient.directAcctBar != command.directAcctBar ||
                existingPatient.custCd != command.custCd ||
                existingPatient.hospChartNo != command.hospChartNo ||
                existingPatient.memo != command.memo ||
                existingPatient.reportLanCd != command.reportLanCd ||
                existingPatient.remark != command.remark ||
                existingPatient.reqRegYn != command.reqRegYn ||
                existingPatient.agmtRegYn != command.agmtRegYn ||
                existingPatient.mediSbjtNm != command.mediSbjtNm ||
                existingPatient.drNm != command.drNm ||
                existingPatient.sikRoom != command.sikRoom ||
                existingPatient.spcmTakeDt != command.spcmTakeDt ||
                existingPatient.spcmCnt != command.spcmCnt

            val updateCommand = PatientUpdateCommand(
                tstReqPathCd = command.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = command.tstReqStatCd,
                patNm = command.patNm,
                patRrn1 = command.patRrn1,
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
                spcmCnt = command.spcmCnt
            )

            patientEntity.update(updateCommand, creator)
            val savedPatientEntity = patientRepository.save(patientEntity)

            // Track: Patient was modified ONLY if changes were detected
            changeTracker = TstRequestChangeTracker(
                patientModified = hasChanges,
                patientEntity = savedPatientEntity
            )
        }

        // 2 & 3. 검사항목/검체항목 (추가 전용 delta — 청구마감된 항목 있으면 제외)
        if (!command.tstItems.isNullOrEmpty()) {
            val existingTstItems = tstItemCustomRepository
                .findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            val isBillingClosed = existingTstItems.any { it.closingCd == "CLCD_Y" }

            if (!isBillingClosed) {
                // 2. 검사항목
                val existingTstCds = existingTstItems.map { it.tstCd }.toSet()
                val newTstItemCmds = command.tstItems.filter { it.tstCd !in existingTstCds }
                if (newTstItemCmds.isNotEmpty()) {
                    val newTstItems = newTstItemCmds.map { cmd ->
                        tstItemMapper.toDomain(cmd, tstReqDt, tstReqNo, command.tstReqPathCd, tstReqDivCd, tstReqStatCd, creator, now)
                    }
                    tstItemCustomRepository.fetchAndApplyCharges(newTstItems, command.custCd, tstReqDt)
                    tstItemTatApplyService.applyTatDt(newTstItems, tstReqDt)
                    val savedTstItems = tstItemRepository.saveAll(newTstItems)
                    changeTracker = changeTracker.copy(tstItemsInserted = savedTstItems)
                }

                // 3. 검체항목
                val existingSpcms = spcmCustomRepository
                    .findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                val existingSpcmCds = existingSpcms.map { it.spcmCd }.toSet()
                val newSpcmCds = command.tstItems
                    .mapNotNull { it.spcmCd }
                    .distinct()
                    .filter { it !in existingSpcmCds }

                if (newSpcmCds.isNotEmpty()) {
                    val maxSpcmNo = existingSpcms.maxOfOrNull { it.spcmNo } ?: 0
                    val newSpcms = newSpcmCds.mapIndexed { index, spcmCd ->
                        com.idrsys.ailis.req.domain.model.Spcm(
                            spcmId = null,
                            tstReqDt = tstReqDt,
                            tstReqNo = tstReqNo,
                            spcmNo = maxSpcmNo + index + 1,
                            parentTstReqSpcmId = null,
                            spcmCd = spcmCd,
                            spcmStatCd = command.spcmStatCd,
                            spcmMemo = null,
                            spcmTakeDt = command.spcmTakeDt,
                            spcmStrgDtime = null,
                            removeYn = false,
                            rackCd = null,
                            rackPositRow = null,
                            rackPositCol = null,
                            creator = creator,
                            createDtime = now,
                            updater = creator,
                            updateDtime = now
                        )
                    }
                    val savedSpcms = spcmRepository.saveAll(newSpcms).toList()
                    changeTracker = changeTracker.copy(spcmsInserted = savedSpcms)
                }
            }
        }

        // 4. 참조항목 (delete-insert strategy with change tracking)
        if (!command.refItems.isNullOrEmpty()) {
            validateRefItems(command.refItems)

            // 1. Query existing RefItems BEFORE delete to detect changes
            val existingRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            val existingRefMap = existingRefItems.associateBy { it.refCd }
            val newRefMap = command.refItems.associateBy { it.refCd }

            // 2. Detect refCont changes
            val changedRefCds = mutableListOf<String>()
            for ((refCd, newCmd) in newRefMap) {
                val existingRef = existingRefMap[refCd]
                if (existingRef == null || existingRef.refCont != newCmd.refCont) {
                    // New refCd OR refCont changed
                    changedRefCds.add(refCd)
                }
            }

            // 3. Delete-insert
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

            val refItems = command.refItems.map { cmd ->
                refItemMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
            }
            refItemRepository.saveAll(refItems)

            // 4. Track changed RefItems (re-query ONLY changed ones for final state with refNm)
            if (changedRefCds.isNotEmpty()) {
                val finalRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                val changedRefItems = finalRefItems.filter { it.refCd in changedRefCds }
                changeTracker = changeTracker.copy(refItemsChanged = changedRefItems)
            }
        }

        // 5. 저장 성공 응답 생성
        val savedResponse = TstRequestSaveResponse(patientId = patientId, tstReqDt = tstReqDt, tstReqNo = tstReqNo)

        // 6. 히스토리 저장 (RQST_W 제외)
        if(tstReqStatCd != "RQST_W") {
            saveHistories(changeTracker, tstReqDt, tstReqNo, tstReqStatCd, hstCd, hstMemo, creator, now)
        }

        return savedResponse
    }

    /**
     * 의뢰 수정 시 히스토리 저장 (optimized version using change tracker)
     *
     * This method uses the TstRequestChangeTracker to avoid re-querying entities.
     * Only creates history for entities that were actually modified or inserted.
     *
     * Business Rules:
     * - Patient: Save history for both INSERT (HST_C) and UPDATE (HST_M) operations
     * - TstItem: Save history for INSERT operations (수정없음)
     * - Spcm: Save history for INSERT operations (수정없음)
     * - RefItem: Only save history if refCont changed (tracked in changeTracker)
     */
    private suspend fun saveHistories(
        changeTracker: TstRequestChangeTracker,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstReqStatCd: String,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        now: LocalDateTime
    ) {
        // Skip if nothing changed
        if (!changeTracker.hasChanges()) {
            return
        }

        // 1. Patient history (for both creation and modification)
        // 신규(patientCreated)는 호출부 hstCd 그대로, 수정(patientModified)은 항상 HST_M
        val patientHstCd = if (changeTracker.patientCreated) hstCd else "HST_M"
        val patientHst = if ((changeTracker.patientCreated || changeTracker.patientModified)
                            && changeTracker.patientEntity != null) {
            patientHstMapper.toHstDomain(
                patient = changeTracker.patientEntity,
                hstCd = patientHstCd,
                hstMemo = hstMemo,
                worker = worker,
                workDtime = now
            )
        } else {
            null
        }

        val savedPatientHst = if (patientHst != null) {
            patientHstRepository.save(patientHst)
        } else {
            null
        }

        // 2. TstItem history (ONLY for INSERT operations)
        if (changeTracker.tstItemsInserted.isNotEmpty()) {
            val tstItemHsts = changeTracker.tstItemsInserted.map { tstItem ->
                tstItemHstMapper.toHstDomain(tstItem, hstCd, hstMemo, worker, now)
            }
            tstItemHstRepository.saveAll(tstItemHsts)
        }

        // 3. Spcm history (ONLY for INSERT operations)
        if (changeTracker.spcmsInserted.isNotEmpty()) {
            val spcmHsts = changeTracker.spcmsInserted.map { spcm ->
                spcmHstMapper.toHstDomain(spcm, hstCd, hstMemo, worker, now)
            }
            spcmHstRepository.saveAll(spcmHsts)
        }

        // 4. RefItem history (ONLY if changed - tracked in changeTracker)
        if (changeTracker.refItemsChanged.isNotEmpty()) {
            val refItemHsts = changeTracker.refItemsChanged.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, hstCd, hstMemo, worker, now)
            }
            refItemHstRepository.saveAll(refItemHsts)
        }

        // 5. TstTrn transaction record (only if Patient history was saved)
        if (savedPatientHst != null) {
            val tstTrn = tstTrnMapper.toDomain(
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstReqStatCd = tstReqStatCd,
                patientHstId = savedPatientHst.patientHstId
                    ?: throw UserDefinedException("DATA_INTEGRITY_ERROR", "PatientHst ID not generated"),
                creator = worker,
                now = now
            )
            tstTrnRepository.save(tstTrn)
        }
    }

    @Transactional(readOnly = true)
    override suspend fun isRequestCdExists(tstReqDt: LocalDate, tstReqNo: Long): Boolean {
        return patientCustomRepository.existByRequestCd(tstReqDt, tstReqNo)
    }

    // 접수 검사의뢰 , 의뢰일자.의뢰번호 단 건 조회
    @Transactional(readOnly = true)
    override suspend fun findTstRequestByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): TstRequestDetailResponse {
        // 1. 수진자 기본정보
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND","Patient not found with tstReqDt: $tstReqDt , tstReqNo: $tstReqNo")

        // 2. 고객
        val custResponses = salesServiceClient.getCustList(custCds = listOfNotNull(patient.custCd))
        val custInfo = custResponses?.firstOrNull()
            ?: throw UserDefinedException("NOT_FOUND","Customer not found with custCd: ${patient.custCd}")

        // 3. 영업담당자 from sales-service
        val salsPicList = salesServiceClient.getSalsPicList(custCd = patient.custCd!!)

        // 4. 검사항목 1:N - fetch and map in one expression
        val tstItemsResponse = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { tstItemMapper.toResponse(it) }


        // 5. 참조항목 1:N - fetch and map in one expression
        val refItemsResponse = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { refItemMapper.toResponse(it) }

        // 6. 수진자 기본정보 MapStruct
        val tstRequestDetailResponse = tstRequestMapper.toDetailResponse(patient)

        // 7. 기타정보 추가
        return tstRequestDetailResponse.copy(
            // 고객정보 from sales-service
            custNm = custInfo.custNm,
            telNo = custInfo.telNo,
            branchCd = custInfo.branchCd,
            bzoffiCd = custInfo.bzoffiCd,
            // 영업담당자 from sales-service
            salsPics = salsPicList,
            // 검사항목 and 참조항목
            tstItems = tstItemsResponse,
            refItems = refItemsResponse
        )
    }

    // 접수 검사의뢰 일괄 삭제
    override suspend fun deleteTstRequests(searchParams: List<TstRequestSearchParam>, worker: String) {
        // 1. 접수일자, 접수번호 pair
        val pairs = searchParams.map { it.tstReqDt to it.tstReqNo }

        // 2. 벌크 쿼리: 해당되는 수진자 목록
        val patients = patientCustomRepository.findPatientsByTstReqDtAndTstReqNoPairs(pairs)

        // 3. Build map for efficient lookup: (tstReqDt, tstReqNo) -> PatientInfo
        val patientMap = patients.associateBy { it.tstReqDt to it.tstReqNo }

        // 4. Validate all patients (fail-fast)
        val patientsToDelete = mutableListOf<PatientInfo>()
        for (searchParam in searchParams) {
            val key = searchParam.tstReqDt to searchParam.tstReqNo
            val patient = patientMap[key]
                ?: throw UserDefinedException(
                    "NOT_FOUND",
                    "Patient not found with tstReqDt: ${searchParam.tstReqDt}, tstReqNo: ${searchParam.tstReqNo}"
                )

            patientsToDelete.add(patient)
        }

        // 5. 모든 검증 통과 후 삭제 진행
        for (patient in patientsToDelete) {
            val tstReqDt = patient.tstReqDt
            val tstReqNo = patient.tstReqNo

            if (patient.tstReqStatCd == "RQST_W") {
                // CASE 1: RQST_W - Hard delete, NO history
                hardDeleteTstRequest(tstReqDt, tstReqNo, patient.patientId)
            } else {
                // CASE 2: Other statuses - Soft delete + history
                softDeleteTstRequest(patient, worker, LocalDateTime.now())
            }
        }
    }

    /**
     * Hard delete: Remove all data without history (for RQST_W status only)
     */
    private suspend fun hardDeleteTstRequest(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        patientId: String
    ) {
        // Delete child tables first (FK constraints)
        refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        tstItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        patientRepository.deleteById(patientId)
    }

    /**
     * Soft delete: Mark Patient as deleted (useYn = N) and save full history
     */
    private suspend fun softDeleteTstRequest(
        patient: PatientInfo,
        worker: String,
        now: LocalDateTime
    ) {
        val tstReqDt = patient.tstReqDt
        val tstReqNo = patient.tstReqNo
        val hstCd = HstCd.DELETE.code
        val hstMemo = "관리자 삭제"

        // 1. Soft delete Patient (useYn = N)
        val patientEntity = patientRepository.findById(patient.patientId)
            ?: throw UserDefinedException("NOT_FOUND", "Patient entity not found")
        patientEntity.delete(worker)
        patientRepository.save(patientEntity)

        // 2. PatientHst insert
        val patientHst = patientHstMapper.toHstDomain(patientEntity, hstCd, hstMemo, worker, now)
        val savedPatientHst = patientHstRepository.save(patientHst)

        // 3. TstItem history + hard delete
        val tstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (tstItems.isNotEmpty()) {
            val tstItemHsts = tstItems.map { tstItemInfo ->
                tstItemHstMapper.toHstDomainFromInfo(tstItemInfo, hstCd, hstMemo, worker, now)
            }
            tstItemHstRepository.saveAll(tstItemHsts)
            tstItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        }

        // 4. Spcm history + hard delete
        val spcms = spcmCustomRepository.findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (spcms.isNotEmpty()) {
            val spcmHsts = spcms.map { spcmInfo ->
                spcmHstMapper.toHstDomainFromInfo(spcmInfo, hstCd, hstMemo, worker, now)
            }
            spcmHstRepository.saveAll(spcmHsts)
            spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        }

        // 5. RefItem history + hard delete
        val refItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (refItems.isNotEmpty()) {
            val refItemHsts = refItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, hstCd, hstMemo, worker, now)
            }
            refItemHstRepository.saveAll(refItemHsts)
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        }

        // 6. TstTrn transaction record (using original tstReqStatCd)
        val tstTrn = tstTrnMapper.toDomain(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqStatCd = patient.tstReqStatCd ?: "UNKNOWN",  // Keep original status
            patientHstId = savedPatientHst.patientHstId!!,
            creator = worker,
            now = now
        )
        tstTrnRepository.save(tstTrn)
    }

    /**
     * 연동 의뢰 취소 (논리 삭제)
     * - 마감된 검사항목(CLCD_Y)이 있으면 취소 거부
     * - rbs_patient → RQST_C, rbs_tst_item → RQST_C + LACD_DRAFT, rbs_spcm → RQST_C
     * - HST_D 이력 생성
     */
    @Transactional
    override suspend fun cancelTstRequest(tstReqDt: LocalDate, tstReqNo: Long, worker: String) {
        val now = LocalDateTime.now()
        val hstCd = HstCd.DELETE.code
        val hstMemo = "연동의뢰취소"

        // 1. 검사항목 마감 여부 확인
        val tstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (tstItems.any { it.closingCd == "CLCD_Y" }) {
            throw UserDefinedException("BILLING_CLOSED", "마감된 검사항목이 있어 취소할 수 없습니다.")
        }

        // 2. 수진자 상태 → RQST_C
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND", "수진자 정보를 찾을 수 없습니다: $tstReqDt/$tstReqNo")
        val patientEntity = patientRepository.findById(patient.patientId)
            ?: throw UserDefinedException("NOT_FOUND", "수진자 엔티티를 찾을 수 없습니다.")
        patientEntity.updateStatus("RQST_C", worker)
        patientRepository.save(patientEntity)

        // 3. 검사항목 상태 → RQST_C, LIMS 전송상태 → LACD_DRAFT
        tstItemCustomRepository.cancelByTstReqDtAndTstReqNo(tstReqDt, tstReqNo, worker, now)

        // 4. 검체항목 상태 → RQST_C
        spcmCustomRepository.cancelByTstReqDtAndTstReqNo(tstReqDt, tstReqNo, worker, now)

        // 5. 이력 생성 (업데이트 후 재조회하여 변경된 상태 기록)
        val patientHst = patientHstMapper.toHstDomain(patientEntity, hstCd, hstMemo, worker, now)
        val savedPatientHst = patientHstRepository.save(patientHst)

        val updatedTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (updatedTstItems.isNotEmpty()) {
            val tstItemHsts = updatedTstItems.map { tstItemHstMapper.toHstDomainFromInfo(it, hstCd, hstMemo, worker, now) }
            tstItemHstRepository.saveAll(tstItemHsts)
        }

        val updatedSpcms = spcmCustomRepository.findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (updatedSpcms.isNotEmpty()) {
            val spcmHsts = updatedSpcms.map { spcmHstMapper.toHstDomainFromInfo(it, hstCd, hstMemo, worker, now) }
            spcmHstRepository.saveAll(spcmHsts)
        }

        // 6. 트랜잭션 기록
        val tstTrn = tstTrnMapper.toDomain(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqStatCd = "RQST_C",
            patientHstId = savedPatientHst.patientHstId
                ?: throw UserDefinedException("DATA_INTEGRITY_ERROR", "PatientHst ID not generated"),
            creator = worker,
            now = now
        )
        tstTrnRepository.save(tstTrn)
    }

    // 참조항목 조회 1:N
    override suspend fun findRefItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemResponse> {
        return refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { refItemMapper.toResponse(it) }
            ?: emptyList()
    }

    // 참조항목 추가/수정 (RefItems only - no Patient modification)
    override suspend fun addRefItems(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: RefItemAddCommand,
        creator: String
    ) {
        val now = LocalDateTime.now()

        // 1. Validate test request exists
        patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND", "Test request not found: $tstReqDt / $tstReqNo")

        validateRefItems(command.refItems)

        // 2. Query existing RefItems to detect changes
        val existingRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val existingRefMap = existingRefItems.associateBy { it.refCd }
        val newRefMap = command.refItems.associateBy { it.refCd }

        // 3. Detect refCont changes AND deletions
        val changedRefCds = mutableListOf<String>()
        val deletedRefItems = mutableListOf<RefItemInfo>()

        // Check for new or modified items
        for ((refCd, newCmd) in newRefMap) {
            val existingRef = existingRefMap[refCd]
            if (existingRef == null || existingRef.refCont != newCmd.refCont) {
                // New refCd OR refCont changed
                changedRefCds.add(refCd)
            }
        }

        // Check for deleted items (exist in DB but not in new command)
        for ((refCd, existingRef) in existingRefMap) {
            if (refCd !in newRefMap) {
                deletedRefItems.add(existingRef)
            }
        }

        // 4. Delete-insert
        refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val refItems = command.refItems.map { cmd ->
            refItemMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
        }
        refItemRepository.saveAll(refItems)

        // 5. Collect ALL history data (deleted + changed)
        val allRefItemHsts = mutableListOf<com.idrsys.ailis.req.domain.model.RefItemHst>()

        // Add deleted items history
        if (deletedRefItems.isNotEmpty()) {
            val deletedHsts = deletedRefItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, command.hstCd, command.hstMemo, creator, now)
            }
            allRefItemHsts.addAll(deletedHsts)
        }

        // Add changed items history
        if (changedRefCds.isNotEmpty()) {
            val finalRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            val changedRefItems = finalRefItems.filter { it.refCd in changedRefCds }
            val changedHsts = changedRefItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, command.hstCd, command.hstMemo, creator, now)
            }
            allRefItemHsts.addAll(changedHsts)
        }

        // 6. Save all histories in one batch
        if (allRefItemHsts.isNotEmpty()) {
            refItemHstRepository.saveAll(allRefItemHsts)
        }
    }

    override suspend fun deleteRefItems(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: RefItemDeleteCommand,
        worker: String
    ) {
        if (command.refCds.isEmpty()) return
        val now = LocalDateTime.now()

        patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND", "Test request not found: $tstReqDt / $tstReqNo")

        val itemsToDelete = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            .filter { it.refCd in command.refCds }

        if (itemsToDelete.isEmpty()) return

        refItemCustomRepository.deleteByTstReqDtAndTstReqNoAndRefCds(tstReqDt, tstReqNo, command.refCds)

        val hsts = itemsToDelete.map { refItemInfo ->
            refItemHstMapper.toHstDomainFromInfo(refItemInfo, command.hstCd, command.hstMemo, worker, now)
        }
        refItemHstRepository.saveAll(hsts)
    }

    private suspend fun validateRefItems(refItems: List<RefItemSaveCommand>) {
        if (refItems.isEmpty()) return

        val refCds = refItems.map { it.refCd }
        val validationMap = tstServiceClient.getRefValidationInfoByRefCds(refCds)
            ?.associateBy { it.refCd } ?: return

        for (refItem in refItems) {
            if (refItem.refCont.isBlank()) continue
            val info = validationMap[refItem.refCd] ?: continue

            when (info.refType) {
                "TA_SB", "TA_RB" -> {
                    val allowed = parseRefOptions(info.dataFormat)
                    if (allowed.isNotEmpty() && refItem.refCont !in allowed) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Invalid value '${refItem.refCont}' for ref '${refItem.refCd}'"
                        )
                    }
                }
                else -> {
                    if (info.dataFormat.isNotBlank() && !refItem.refCont.matches(Regex(info.dataFormat))) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Invalid format for ref '${refItem.refCd}'"
                        )
                    }
                    if (info.rangeChkYn) {
                        val num = refItem.refCont.toDoubleOrNull()
                            ?: throw UserDefinedException(
                                "INVALID_REF_CONT",
                                "Numeric value required for ref '${refItem.refCd}'"
                            )
                        if (num < info.refMinVal || num > info.refMaxVal) {
                            throw UserDefinedException(
                                "INVALID_REF_CONT",
                                "Value out of range for ref '${refItem.refCd}'. Range: [${info.refMinVal}, ${info.refMaxVal}]"
                            )
                        }
                    }
                    if (info.dataFormat.isBlank() && info.refSize > 0 && refItem.refCont.length > info.refSize) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Value too long for ref '${refItem.refCd}'. Max: ${info.refSize}"
                        )
                    }
                }
            }
        }
    }

    private fun parseRefOptions(dataFormat: String): List<String> {
        val match = Regex("""\(([^)]+)\)""").find(dataFormat) ?: return emptyList()
        return match.groupValues[1].split("|").map { it.trim() }
    }
}
