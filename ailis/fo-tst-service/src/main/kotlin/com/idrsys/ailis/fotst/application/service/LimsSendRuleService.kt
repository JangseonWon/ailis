package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.fotst.application.dto.query.MissingFieldInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.required.repository.limsSendRule.LimsSendRuleCustomRepository
import com.idrsys.ailis.fotst.application.usecase.LimsSendRuleUseCase
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service

@Service
class LimsSendRuleService(
    private val limsSendRuleCustomRepository: LimsSendRuleCustomRepository
) : LimsSendRuleUseCase {

    companion object {
        private val REF_ITEMS_PATTERN = Regex("^refItems\\((.+)\\)$")
    }

    override suspend fun getRulesByTstCds(tstCds: List<String>): List<LimsSendRuleInfo> {
        return limsSendRuleCustomRepository.findRulesByTstCds(tstCds)
    }

    override suspend fun validateAndThrow(command: TstRequestSaveCommand) {
        val tstCds = command.tstItems?.map { it.tstCd }?.distinct() ?: return
        if (tstCds.isEmpty()) return

        val rules = limsSendRuleCustomRepository.findRulesByTstCds(tstCds)
        if (rules.isEmpty()) return

        val missingFields = mutableListOf<MissingFieldInfo>()

        for (rule in rules) {
            for (field in rule.requiredFields) {
                if (!field.requiredYn) continue
                if (field.sourceColumn.isNullOrBlank()) continue

                val value = extractValue(command, field.sourceColumn, rule.tstCd)
                if (value.isNullOrBlank()) {
                    missingFields.add(
                        MissingFieldInfo(
                            tstCd = rule.tstCd,
                            fieldCd = field.fieldCd,
                            fieldNm = field.fieldNm
                        )
                    )
                }
            }
        }

        if (missingFields.isNotEmpty()) {
            val detail = missingFields.joinToString(", ") { "${it.fieldNm}(${it.tstCd})" }
            throw UserDefinedException(
                "LIMS_REQUIRED_FIELD_MISSING",
                "필수 입력 항목이 누락되었습니다: $detail"
            )
        }
    }

    private fun extractValue(
        command: TstRequestSaveCommand,
        sourceColumn: String,
        tstCd: String
    ): String? {
        // refItems(TAxxxx) 패턴 체크
        val refMatch = REF_ITEMS_PATTERN.find(sourceColumn)
        if (refMatch != null) {
            val refCd = refMatch.groupValues[1]
            return command.refItems
                ?.find { it.refCd == refCd }
                ?.refCont
                ?.ifBlank { null }
        }

        // 직접 필드 매핑
        return when (sourceColumn) {
            "tstReqDt" -> command.tstReqDt.toString()
            "tstReqNo" -> command.tstReqNo.toString()
            "patNm" -> command.patNm.ifBlank { null }
            "patBday" -> command.patBday?.toString()
            "patAge" -> command.patAge?.toString()
            "patGenderCd" -> command.patGenderCd?.ifBlank { null }
            "hospChartNo" -> command.hospChartNo?.ifBlank { null }
            "custCd" -> command.custCd.ifBlank { null }
            "mediSbjtNm" -> command.mediSbjtNm?.ifBlank { null }
            "sikRoom" -> command.sikRoom?.ifBlank { null }
            "drNm" -> command.drNm?.ifBlank { null }
            "spcmNm" -> {
                // 해당 tstCd의 검체코드 존재 여부로 판단
                val hasSpecimen = command.tstItems
                    ?.filter { it.tstCd == tstCd }
                    ?.any { !it.spcmCd.isNullOrBlank() }
                    ?: false
                if (hasSpecimen) "Y" else null
            }
            "spcmCnt" -> command.spcmCnt?.toString()
            "spcmTakeDt" -> command.spcmTakeDt?.toString()
            "remark" -> command.remark?.ifBlank { null }
            else -> null // 알 수 없는 sourceColumn → skip
        }
    }
}
