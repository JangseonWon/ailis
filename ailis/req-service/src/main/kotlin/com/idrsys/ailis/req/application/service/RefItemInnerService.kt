package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpsertInnerCommand
import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpsertItem
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import com.idrsys.ailis.req.application.dto.response.RefItemUpsertResponse
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.RefItemInnerUseCase
import com.idrsys.ailis.req.shared.mapper.RefItemHstMapper
import com.idrsys.ailis.req.shared.mapper.RefItemMapper
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class RefItemInnerService(
    private val refItemCustomRepository: RefItemCustomRepository,
    private val refItemRepository: RefItemRepository,
    private val refItemHstRepository: RefItemHstRepository,
    private val refItemMapper: RefItemMapper,
    private val refItemHstMapper: RefItemHstMapper,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val tstServiceClient: TstServicePort
) : RefItemInnerUseCase {

    override suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse> {
        return refItemCustomRepository.findRefItemsByKey(tstReqDt, tstReqNo, tstCd)
            .map { RefItemInnerResponse(refCd = it.refCd, refNm = it.refNm, refCont = it.refCont) }
    }

    override suspend fun getLabsExtensions(
        tstReqDt: LocalDate, tstReqNo: Long, tstCd: String,
        custTstCd: String, custCd: String
    ): List<RefItemInnerResponse> {
        return refItemCustomRepository.findLabsExtensions(tstReqDt, tstReqNo, tstCd, custTstCd, custCd)
    }

    @Transactional
    override suspend fun upsertRefItems(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: RefItemUpsertInnerCommand
    ): RefItemUpsertResponse {
        val now = LocalDateTime.now()

        // 1. 마감 체크
        val tstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        if (tstItems.any { it.closingCd == "CLCD_Y" }) {
            throw UserDefinedException("BILLING_CLOSED", "마감된 검사항목이 있어 수정할 수 없습니다.")
        }

        // 2. ref_cd 유효성 검증
        validateRefItems(command.items)

        // 3. 기존 ref_items 조회
        val existingMap = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            .associateBy { it.refCd }

        // 4. 부분 upsert
        var inserted = 0
        var updated = 0
        val changedRefCds = mutableListOf<String>()

        for (item in command.items) {
            val existing = existingMap[item.refCd]
            if (existing != null) {
                if (existing.refCont != item.refCont) {
                    refItemCustomRepository.updateRefCont(
                        tstReqDt, tstReqNo, item.refCd,
                        item.refCont, command.updater, now
                    )
                    updated++
                    changedRefCds.add(item.refCd)
                }
            } else {
                val saveCmd = RefItemSaveCommand(refCd = item.refCd, refCont = item.refCont)
                val newItem = refItemMapper.toDomain(saveCmd, tstReqDt, tstReqNo, command.updater, now)
                refItemRepository.save(newItem)
                inserted++
                changedRefCds.add(item.refCd)
            }
        }

        // 5. 이력 생성 (변경건만, limsApplyCd = LACD_SEND)
        if (changedRefCds.isNotEmpty()) {
            val finalItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            val changedItems = finalItems.filter { it.refCd in changedRefCds }
            val hsts = changedItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfoWithApplyCd(
                    refItemInfo, "HST_M", null, command.updater, now, "LACD_SEND"
                )
            }
            refItemHstRepository.saveAll(hsts)
        }

        return RefItemUpsertResponse(inserted = inserted, updated = updated)
    }

    private suspend fun validateRefItems(items: List<RefItemUpsertItem>) {
        if (items.isEmpty()) return

        val refCds = items.map { it.refCd }
        val validationMap = tstServiceClient.getRefValidationInfoByRefCds(refCds)
            ?.associateBy { it.refCd } ?: return

        for (item in items) {
            if (item.refCont.isBlank()) continue
            val info = validationMap[item.refCd] ?: continue

            when (info.refType) {
                "TA_SB", "TA_RB" -> {
                    val allowed = parseRefOptions(info.dataFormat)
                    if (allowed.isNotEmpty() && item.refCont !in allowed) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Invalid value '${item.refCont}' for ref '${item.refCd}'"
                        )
                    }
                }
                else -> {
                    if (info.dataFormat.isNotBlank() && !item.refCont.matches(Regex(info.dataFormat))) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Invalid format for ref '${item.refCd}'"
                        )
                    }
                    if (info.rangeChkYn) {
                        val num = item.refCont.toDoubleOrNull()
                            ?: throw UserDefinedException(
                                "INVALID_REF_CONT",
                                "Numeric value required for ref '${item.refCd}'"
                            )
                        if (num < info.refMinVal || num > info.refMaxVal) {
                            throw UserDefinedException(
                                "INVALID_REF_CONT",
                                "Value out of range for ref '${item.refCd}'. Range: [${info.refMinVal}, ${info.refMaxVal}]"
                            )
                        }
                    }
                    if (info.dataFormat.isBlank() && info.refSize > 0 && item.refCont.length > info.refSize) {
                        throw UserDefinedException(
                            "INVALID_REF_CONT",
                            "Value too long for ref '${item.refCd}'. Max: ${info.refSize}"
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
