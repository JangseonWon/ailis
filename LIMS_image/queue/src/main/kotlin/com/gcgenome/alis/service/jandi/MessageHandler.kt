package com.gcgenome.alis.service.jandi

import com.gcgenome.alis.service.teams.TeamsWebhookClient
import com.greencross.lims.jandiwebhook.Webhook
import com.greencross.lims.jandiwebhook.dto.ConnectInfo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpStatusCodeException
import java.io.IOException

@Service
class MessageHandler(
    private val webhooks: Map<String, Webhook>,
    private val teamsWebhookClient: TeamsWebhookClient
) {
    private val logger = LoggerFactory.getLogger(MessageHandler::class.java)

    fun sendExceptionMessage(module: String, message: String) {
        val moduleKey = module.lowercase()
        val webhook = webhooks[moduleKey]
        if (webhook == null) {
            logger.info("$moduleKey 모듈은 에러로그를 수신할 토픽이 정의되지 않았습니다.")
            return
        }

        val title = "ALIS 전송 실패!"
        val details = listOf(ConnectInfo().title("에러 메시지").description(message))
        webhook.sendWithConnectInfos(title, details)

        val source = sourceFor(moduleKey) ?: return
        try {
            teamsWebhookClient.send(source, title, details)
        } catch (exception: IOException) {
            logger.warn("Microsoft Teams webhook notification failed: ${teamsFailureReason(exception)}")
        }
    }

    internal fun sourceFor(module: String): String? = TEAMS_SOURCE_BY_MODULE[module.lowercase()]

    private fun teamsFailureReason(exception: IOException): String {
        val cause = exception.cause
        if (cause is HttpStatusCodeException) return "HTTP ${cause.statusCode.value()}"
        return generateSequence(cause) { it.cause }
            .lastOrNull()
            ?.javaClass
            ?.simpleName
            ?: exception.javaClass.simpleName
    }

    companion object {
        private val TEAMS_SOURCE_BY_MODULE = mapOf(
            "genomehealth" to "GENOMEHEALTH",
            "riskscreen" to "RISKSCREEN",
            "genedoctor" to "GENEDOCTOR",
            "cyp2c9" to "CYP",
            "dmpk" to "DMPK",
            "fmr1" to "FMR",
            "nipt" to "NIPT",
            "gjb2" to "GJB2",
            "mlpa" to "MLPA",
            "cancerch" to "CANCERCH",
            "panel" to "PANEL",
            "microbiome-lady" to "MICROBIOME-LADY",
            "alloseq" to "ALLOSEQ",
            "genotype" to "GENOTYPE",
            "healthcheck" to "HEALTHCHECK",
            "guardant" to "GUARDANT"
        )
    }
}
