package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.ailis.datacoll.application.usecase.BankDepositSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositInfo
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositSaveCommand
import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.flow.flowBatchJob
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 은행 입금 내역 동기화 배치
 *
 * Job ID: BANK_DEPOSIT_SYNC_JOB
 * 스케줄: 일배치 (매일 1회), 기본 조회범위 오늘 ~ 7일 전
 *
 * 데이터 흐름:
 * 1. base-service BzVal(BANKINFO) → 은행 계좌 목록
 * 2. sales-service → SAP ZFI_IF_RE_020 호출 (IT_712 전달, IT_713 수신)
 * 3. 날짜 파싱 및 변환
 * 4. sales-service 배치 저장 (BELNR 기준 중복 제외)
 */
@BatchJobComponent(jobId = "BANK_DEPOSIT_SYNC_JOB")
class BankDepositSyncJob(
    private val useCase: BankDepositSyncUseCase
) : BatchJob {

    private val log = KotlinLogging.logger {}
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    override fun makeParam(context: BatchJobContext): Map<String, Any> =
        if (context.params.isEmpty()) {
            val today = LocalDate.now()
            mapOf(
                "startDt" to today.minusDays(7).format(dateFormatter),
                "endDt" to today.format(dateFormatter)
            )
        } else {
            requireNotNull(context.params["startDt"]) { "Required parameter 'startDt' is missing" }
            requireNotNull(context.params["endDt"]) { "Required parameter 'endDt' is missing" }
            context.params
        }

    private val executor = flowBatchJob<BankDepositInfo, BankDepositSaveCommand> {
        config {
            chunkSize = 50
            skipOnError = false
            retryPredicate = { _, attempt -> attempt <= 3 }
        }

        pipeline {
            reader { context ->
                val startDt = context.params["startDt"] as String
                val endDt = context.params["endDt"] as String

                flow {
                    val bankList = useCase.readBankList()
                    val deposits = useCase.readBankDeposits(startDt, endDt, bankList)
                    deposits.forEach { emit(it) }
                }
            }

            processor { item, _ ->
                useCase.processBankDeposit(item)
                // null 반환 시 자동 skip
            }

            writer { chunk, _ ->
                useCase.writeBankDeposits(chunk)
                log.info { "은행 입금 내역 chunk 완료: ${chunk.size}건" }
            }
        }
    }

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        log.info { "은행 입금 내역 동기화 배치 시작: startDt=${context.params["startDt"]}, endDt=${context.params["endDt"]}" }
        return executor.execute(context)
    }
}
