package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstAmendInfo
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendConfirmCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendRejectCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.NotiAction
import com.idrsys.ailis.req.application.dto.response.TstAmendDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstAmendListResponse
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRefCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.tstAmend.TstAmendCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstAmend.TstAmendRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.TstAmendUseCase
import com.idrsys.ailis.req.domain.model.Patient
import com.idrsys.ailis.req.domain.model.RefItem
import com.idrsys.ailis.req.domain.model.TstAmend
import com.idrsys.ailis.req.shared.mapper.RefItemMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.LocalDate
import java.time.LocalDateTime
import com.fasterxml.jackson.databind.ObjectMapper
import java.util.*

@Service
class TstAmendService(
    private val om: ObjectMapper,
    private val tstAmendRepository: TstAmendRepository,
    private val tstAmendCustomRepository: TstAmendCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val externalRequestCustomRepository: ExternalRequestCustomRepository,
    private val externalRequestRefCustomRepository: ExternalRequestRefCustomRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val patientRepository: PatientRepository,
    private val refItemCustomRepository: RefItemCustomRepository,
    private val refItemRepository: RefItemRepository,
    private val refItemMapper: RefItemMapper,
) : TstAmendUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    // ================================================================
    // processClosedAmend — @Transactional worker
    // orchestrator가 호출, 커밋 후 NotiAction 기반 알림 발송
    // ================================================================
    @Transactional
    override suspend fun processClosedAmend(
        stgInfo: ExternalRequestResponse,
        patchPayload: String,
    ): NotiAction? {
        val tstReqDt = stgInfo.tstReqDt
        val tstReqNo = stgInfo.tstReqNo
        if (tstReqNo <= 0) return null // CT sync 중에는 tstReqNo=0 → skip

        val custCd = stgInfo.custCd
        val custTstReqNo = stgInfo.custTstReqNo
        val custTstCd = stgInfo.custTstCd

        // 0. 마감 여부 재확인 (Controller에서 heuristic으로 호출되므로 실제 마감 상태 검증)
        val existingItems = tstItemCustomRepository
            .findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val isClosed = existingItems.any { it.closingCd == "CLCD_Y" }
        if (!isClosed) return null // 마감 아니면 amend 불필요

        // 1. Item diff 판정
        val currentTstCds = existingItems
            .filter { it.tstReqStatCd != "RQST_C" }
            .map { it.tstCd }
            .toSet()

        val stgTstCds = externalRequestCustomRepository
            .findActiveTstCdsByCustTstReqNo(custCd, custTstReqNo)

        val hasItemDiff = currentTstCds != stgTstCds

        return if (hasItemDiff) {
            handleItemDiff(tstReqDt, tstReqNo, custCd, custTstReqNo, custTstCd, currentTstCds, stgTstCds, patchPayload)
        } else {
            handleNoItemDiff(tstReqDt, tstReqNo, custCd, custTstReqNo, custTstCd, patchPayload)
        }
    }

    // ── 금액영향 경로 ──
    private suspend fun handleItemDiff(
        tstReqDt: LocalDate, tstReqNo: Long,
        custCd: String, custTstReqNo: String, custTstCd: String,
        currentTstCds: Set<String>, stgTstCds: Set<String>,
        patchPayload: String,
    ): NotiAction? {
        val newDiffSig = computeDiffSignature(currentTstCds, stgTstCds)
        val diffSummaryJson = buildDiffSummaryJson(currentTstCds, stgTstCds)

        // 기존 REJECTED 확인
        val existing = tstAmendCustomRepository.findByReqAndStatus(tstReqDt, tstReqNo, "AMST_REJECTED")

        if (existing != null) {
            if (existing.diffSignature == newDiffSig) {
                log.info("재전송 SKIP: 동일 diff sig [amend={}]", existing.amendId)
                return null
            }
            // 다른 diff → summary UPDATE
            val amend = tstAmendRepository.findById(existing.amendId)!!
            amend.updateDiffSummary(diffSummaryJson, newDiffSig, "SYSTEM")
            tstAmendRepository.save(amend)
            log.info("REJECTED diff 갱신 [amend={}]", existing.amendId)
            return NotiAction(
                amendId = existing.amendId,
                tstReqDt = tstReqDt, tstReqNo = tstReqNo, custCd = custCd,
                amendStatCd = "AMST_REJECTED",
                message = "아이템 변경 내역 갱신 (added=${stgTstCds - currentTstCds}, removed=${currentTstCds - stgTstCds})"
            )
        }

        // 최초 → REJECTED INSERT
        val now = LocalDateTime.now()
        val amend = TstAmend(
            tstReqDt = tstReqDt, tstReqNo = tstReqNo,
            custCd = custCd, custTstReqNo = custTstReqNo, custTstCd = custTstCd,
            amendStatCd = "AMST_REJECTED",
            rejectReasonCd = "AMRJ_ITEM_DIFF",
            diffSignature = newDiffSig,
            patchPayload = patchPayload,
            itemDiffSummary = diffSummaryJson,
            notiRequestedYn = true,
            creator = "SYSTEM", createDtime = now,
            updater = "SYSTEM", updateDtime = now
        ).apply { setNew() }

        val saved = tstAmendRepository.save(amend)
        log.info("최초 REJECTED 생성 [amend={}]", saved.amendId)

        return NotiAction(
            amendId = saved.amendId!!,
            tstReqDt = tstReqDt, tstReqNo = tstReqNo, custCd = custCd,
            amendStatCd = "AMST_REJECTED",
            message = "금액 영향 변경 자동 반려 (added=${stgTstCds - currentTstCds}, removed=${currentTstCds - stgTstCds})"
        )
    }

    // ── 금액무관 경로 ──
    private suspend fun handleNoItemDiff(
        tstReqDt: LocalDate, tstReqNo: Long,
        custCd: String, custTstReqNo: String, custTstCd: String,
        patchPayload: String,
    ): NotiAction? {
        // rbs == stg 체크 (APPLIED 루프 차단)
        val newContentSig = computeContentSignatureFromStg(custCd, custTstCd, custTstReqNo)
        val currentContentSig = computeCurrentContentSignature(tstReqDt, tstReqNo)
        if (newContentSig == currentContentSig) {
            log.info("rbs==stg, no-op [dt={}, no={}]", tstReqDt, tstReqNo)
            return null
        }

        // ON CONFLICT UPSERT
        val amendId = UUID.randomUUID().toString()
        val isInsert = tstAmendCustomRepository.upsertPending(
            amendId = amendId,
            tstReqDt = tstReqDt, tstReqNo = tstReqNo,
            custCd = custCd, custTstReqNo = custTstReqNo, custTstCd = custTstCd,
            contentSignature = newContentSig,
            patchPayload = patchPayload,
            creator = "SYSTEM"
        )

        return if (isInsert) {
            log.info("최초 PENDING 생성 [dt={}, no={}]", tstReqDt, tstReqNo)
            NotiAction(
                amendId = amendId,
                tstReqDt = tstReqDt, tstReqNo = tstReqNo, custCd = custCd,
                amendStatCd = "AMST_PENDING",
                message = "환자정보 변경 확인 필요"
            )
        } else {
            log.info("재전송 PENDING payload 갱신 [dt={}, no={}]", tstReqDt, tstReqNo)
            null
        }
    }

    // ================================================================
    // Confirm
    // ================================================================
    @Transactional
    override suspend fun confirmAmend(amendId: String, userId: String, command: TstAmendConfirmCommand) {
        val amend = tstAmendRepository.findById(amendId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "amend not found")
        if (amend.amendStatCd != "AMST_PENDING")
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "PENDING 상태만 승인 가능")

        // 안전장치 1: item diff 재검증
        val currentTstCds = tstItemCustomRepository
            .findTstItemsByTstReqDtAndTstReqNo(amend.tstReqDt, amend.tstReqNo)
            .filter { it.tstReqStatCd != "RQST_C" }
            .map { it.tstCd }.toSet()
        val stgTstCds = externalRequestCustomRepository
            .findActiveTstCdsByCustTstReqNo(amend.custCd, amend.custTstReqNo)
        if (currentTstCds != stgTstCds) {
            amend.reject("AMRJ_ITEM_DIFF_ON_CONFIRM", userId)
            tstAmendRepository.save(amend)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "confirm 시점에 아이템 변화 감지 — 자동 반려")
        }

        // 안전장치 2: stg 활성 여부 (이미 조회한 stgTstCds 재사용)
        if (stgTstCds.isEmpty()) {
            amend.reject("AMRJ_STG_CANCELLED", userId)
            tstAmendRepository.save(amend)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "stg가 취소되어 반영 불가")
        }

        // stg에서 patient 정보 가져오기
        val stgEntity = externalRequestCustomRepository
            .findExternalRequestDetail(amend.custCd, amend.custTstCd, amend.custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "stg 데이터를 찾을 수 없습니다")

        // 반영 1: rbs_patient UPDATE (stg 최신)
        val patientInfo = patientCustomRepository
            .findPatientByTstReqDtAndTstReqNo(amend.tstReqDt, amend.tstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "patient not found")

        val patient = patientRepository.findById(patientInfo.patientId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "patient entity not found")

        patient.updateFromStg(
            patNm = stgEntity.patNm,
            patGenderCd = stgEntity.patGenderCd,
            patBday = stgEntity.patBday,
            patAge = stgEntity.patAge,
            hospChartNo = stgEntity.hospChartNo,
            mediSbjtNm = stgEntity.mediSbjtNm,
            drNm = stgEntity.drNm,
            sikRoom = stgEntity.sikRoom,
            memo = stgEntity.memo,
            updater = userId
        )
        patientRepository.save(patient)

        // 반영 2: rbs_ref_item DELETE & INSERT (stg 최신 extensions)
        val extensions = externalRequestRefCustomRepository.findExtensions(amend.custCd, amend.custTstReqNo)
        refItemCustomRepository.deleteByTstReqDtAndTstReqNo(amend.tstReqDt, amend.tstReqNo)

        if (extensions.isNotEmpty()) {
            val now = LocalDateTime.now()
            val refItems = extensions.map { ext ->
                refItemMapper.toDomain(
                    com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand(
                        refCd = ext.refCd,
                        refCont = ext.refCont
                    ),
                    amend.tstReqDt, amend.tstReqNo, userId, now
                )
            }
            refItemRepository.saveAll(refItems)
        }

        // 반영 3: 전체 아이템 lims_apply_cd → LACD_DRAFT
        tstItemCustomRepository.bulkUpdateLimsApplyCd(amend.tstReqDt, amend.tstReqNo, "LACD_DRAFT", userId)

        // amend 상태 변경
        amend.apply(userId, command.memo)
        tstAmendRepository.save(amend)

        log.info("amend APPLIED [id={}, dt={}, no={}]", amendId, amend.tstReqDt, amend.tstReqNo)
    }

    // ================================================================
    // Reject (관리자 수동)
    // ================================================================
    @Transactional
    override suspend fun rejectAmend(amendId: String, userId: String, command: TstAmendRejectCommand) {
        val amend = tstAmendRepository.findById(amendId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "amend not found")
        if (amend.amendStatCd != "AMST_PENDING")
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "PENDING 상태만 반려 가능")

        amend.reject("AMRJ_MANUAL", userId, command.memo)
        tstAmendRepository.save(amend)

        log.info("amend 수동 REJECTED [id={}]", amendId)
    }

    // ================================================================
    // 조회
    // ================================================================
    override suspend fun getAmendList(searchParam: TstAmendSearchParam, pageable: Pageable): Page<TstAmendListResponse> {
        val list = tstAmendCustomRepository.findList(searchParam, pageable)
        val count = tstAmendCustomRepository.countList(searchParam)

        val content = list.map { info ->
            TstAmendListResponse(
                amendId = info.amendId,
                tstReqDt = info.tstReqDt, tstReqNo = info.tstReqNo,
                custCd = info.custCd, custTstReqNo = info.custTstReqNo, custTstCd = info.custTstCd,
                amendStatCd = info.amendStatCd,
                rejectReasonCd = info.rejectReasonCd,
                itemDiffSummary = info.itemDiffSummary,
                confirmUser = info.confirmUser, confirmDtime = info.confirmDtime,
                createDtime = info.createDtime
            )
        }

        return PageImpl(content, pageable, count)
    }

    override suspend fun getAmendDetail(amendId: String): TstAmendDetailResponse {
        val info = tstAmendCustomRepository.findDetail(amendId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "amend not found")

        return TstAmendDetailResponse(
            amendId = info.amendId,
            tstReqDt = info.tstReqDt, tstReqNo = info.tstReqNo,
            custCd = info.custCd, custTstReqNo = info.custTstReqNo, custTstCd = info.custTstCd,
            amendStatCd = info.amendStatCd, rejectReasonCd = info.rejectReasonCd,
            diffSignature = info.diffSignature, contentSignature = info.contentSignature,
            patchPayload = info.patchPayload, itemDiffSummary = info.itemDiffSummary,
            confirmUser = info.confirmUser, confirmDtime = info.confirmDtime, confirmMemo = info.confirmMemo,
            createDtime = info.createDtime, updateDtime = info.updateDtime
        )
    }

    // ================================================================
    // Signature 계산
    // ================================================================
    private fun computeDiffSignature(current: Set<String>, stg: Set<String>): String {
        val input = "C:" + current.sorted().joinToString(",") + "|S:" + stg.sorted().joinToString(",")
        return sha256Hex(input)
    }

    private suspend fun computeContentSignatureFromStg(custCd: String, custTstCd: String, custTstReqNo: String): String {
        val stg = externalRequestCustomRepository.findExternalRequestDetail(custCd, custTstCd, custTstReqNo)
            ?: return ""
        val extensions = externalRequestRefCustomRepository.findExtensions(custCd, custTstReqNo)

        val fields = listOfNotNull(
            stg.patNm, stg.patGenderCd, stg.patBday?.toString(),
            stg.patAge?.toString(), stg.hospChartNo,
            stg.mediSbjtNm, stg.drNm, stg.sikRoom, stg.memo
        ).joinToString("|")

        val extFields = extensions.sortedBy { it.refCd }
            .joinToString("|") { "${it.refCd}:${it.refCont}" }

        return sha256Hex("$fields||$extFields")
    }

    private suspend fun computeCurrentContentSignature(tstReqDt: LocalDate, tstReqNo: Long): String {
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: return ""
        val refItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        val fields = listOfNotNull(
            patient.patNm, patient.patGenderCd, patient.patBday?.toString(),
            patient.patAge?.toString(), patient.hospChartNo,
            patient.mediSbjtNm, patient.drNm, patient.sikRoom, patient.memo
        ).joinToString("|")

        val extFields = refItems.sortedBy { it.refCd }
            .joinToString("|") { "${it.refCd}:${it.refCont}" }

        return sha256Hex("$fields||$extFields")
    }

    private fun buildDiffSummaryJson(current: Set<String>, stg: Set<String>): String {
        return om.writeValueAsString(mapOf(
            "before" to current.sorted(),
            "after" to stg.sorted(),
            "added" to (stg - current).sorted(),
            "removed" to (current - stg).sorted()
        ))
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }
}
