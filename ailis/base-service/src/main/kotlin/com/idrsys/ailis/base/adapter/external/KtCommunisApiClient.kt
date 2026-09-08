package com.idrsys.ailis.base.adapter.external

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.idrsys.ailis.base.application.dto.request.sms.SmsMessageInfo
import com.idrsys.ailis.base.application.dto.request.sms.SmsReceiver
import com.idrsys.ailis.base.application.dto.request.sms.SmsSendMessage
import com.idrsys.ailis.base.application.dto.response.SmsSendResult
import com.idrsys.ailis.base.application.required.external.SmsSenderPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

private data class KtSendBody(
    val receiveList: List<SmsReceiver>,
    val messageInfo: SmsMessageInfo
)

@JsonIgnoreProperties(ignoreUnknown = true)
private data class KtSendResponse(
    val transactionid: String? = null,
    val sequenceno: String? = null,
    val returncode: String? = null,
    val returndescription: String? = null,
    val errorcode: String? = null,
    val errordescription: String? = null,
    val data: KtSendData? = null,
) {
    val isSuccess: Boolean
        get() = returncode == "1"

    fun failMessage(): String =
        listOfNotNull(errorcode, errordescription ?: returndescription)
            .joinToString(" ")
            .ifBlank { "KT SMS 발송 실패" }
}

@JsonIgnoreProperties(ignoreUnknown = true)
private data class KtSendData(
    val totalCnt: String? = null,
    val successCnt: String? = null,
    val failCnt: String? = null,
    val failReceiveList: List<String> = emptyList(),
    val trackingList: List<KtTracking> = emptyList(),
    val wrkId: String? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
private data class KtTracking(
    val trackingId: String? = null,
    val customMessageId: String? = null,
)

@Component
class KtCommunisApiClient(
    webClientBuilder: WebClient.Builder,
    @Value("\${kt.communis.api.url}") private val apiUrl: String,
    @Value("\${kt.communis.api.authorization}") private val authorization: String
) : SmsSenderPort {
    private val client = webClientBuilder.build()

    override suspend fun send(message: SmsSendMessage): SmsSendResult {
        val url =
            if (message.messageInfo.channel != null || !message.messageInfo.fileList.isNullOrEmpty())
                apiUrl.replace("CPaaS_sendSMS", "CPaaS_sendMMS")
            else apiUrl

        val response: KtSendResponse = client.post()
            .uri(url)
            .header("Authorization", authorization)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(KtSendBody(message.receiveList, message.messageInfo))
            .retrieve()
            .awaitBody()

        val data = response.data
        return SmsSendResult(
            success = response.isSuccess,
            failMessage = if (response.isSuccess) null else response.failMessage(),
            trackingIds =
                if (data != null && data.trackingList.size == message.receiveList.size)
                    data.trackingList.map { it.trackingId }
                else emptyList(),
            failedReceiveNums = data?.failReceiveList?.toSet() ?: emptySet(),
        )
    }
}
