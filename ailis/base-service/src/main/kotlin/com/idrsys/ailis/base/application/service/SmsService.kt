package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.sms.SmsSendMessage
import com.idrsys.ailis.base.application.dto.request.sms.SmsSendRequest
import com.idrsys.ailis.base.application.required.external.SmsSenderPort
import com.idrsys.ailis.base.application.required.repository.SmsLogCustomRepository
import com.idrsys.ailis.base.application.usecase.SmsUseCase
import com.idrsys.ailis.base.domain.model.SmsLog
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class SmsService(
    private val smsSenderPort: SmsSenderPort,
    private val smsLogCustomRepository: SmsLogCustomRepository
) : SmsUseCase {
    private val log = KotlinLogging.logger {}

    override suspend fun sendSms(request: SmsSendRequest) {
        val now = LocalDateTime.now()
        val creator = request.creator ?: "system"
        val tstReqDt = request.tstReqDt?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val tstReqNo = request.tstReqNo?.toLongOrNull()
        val smsMsg = request.messageInfo.content

        var sendSuccYn = false
        var errMsg: String? = null
        var trackingIds: List<String?> = emptyList()
        var failReceiveNums: Set<String> = emptySet()

        try {
            val result = smsSenderPort.send(
                SmsSendMessage(request.receiveList, request.messageInfo)
            )
            sendSuccYn = result.success
            errMsg = result.failMessage
            trackingIds = result.trackingIds
            failReceiveNums = result.failedReceiveNums
        } catch (e: Exception) {
            errMsg = "시스템 발송 처리 오류"
            throw e
        } finally {
            request.receiveList.forEachIndexed { index, receiver ->
                runCatching {
                    val receiverFailed = receiver.receiveNum in failReceiveNums
                    smsLogCustomRepository.save(
                        SmsLog(
                            smsSendNo = request.messageInfo.callbackNum,
                            smsRecvNo = receiver.receiveNum,
                            smsMsg = smsMsg,
                            tstReqDt = tstReqDt,
                            tstReqNo = tstReqNo,
                            patNm = request.patNm,
                            custCd = request.custCd,
                            custNm = request.custNm,
                            sendSuccYn = sendSuccYn && !receiverFailed,
                            errMsg = if (receiverFailed) errMsg ?: "KT 수신자 발송 실패" else errMsg,
                            userKey = trackingIds.getOrNull(index),
                            atchFileGrupId = request.atchFileGrupId,
                            creator = creator,
                            createDtime = now,
                            updater = creator,
                            updateDtime = now
                        )
                    )
                }.onFailure { e ->
                    log.error(e) { "SMS 로그 저장 실패: recvNo=${receiver.receiveNum}" }
                }
            }
        }

        if (!sendSuccYn) {
            throw IllegalStateException(errMsg ?: "KT SMS 발송 실패")
        }
    }
}
