package com.idrsys.ailis.exgateway.adapter.external

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnFileData
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeFileResultCommand
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeImageResultCommand
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeResultCommand
import com.idrsys.ailis.exgateway.application.required.external.GcgnServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.GcgnProperties
import com.idrsys.ailis.exgateway.shared.exception.ExternalServiceException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.security.KeyFactory
import java.security.spec.RSAPublicKeySpec
import java.util.Base64
import javax.crypto.Cipher

private val logger = KotlinLogging.logger {}

// ──────────────────────────────────────────────────────────────────────
// HTTP 요청 body 전용 내부 DTO (RSA 암호화된 값 포함)
// ──────────────────────────────────────────────────────────────────────

private data class GcgnAccount(val id: String, val pwd: String)

private data class GcgnFileBody(val filename: String, val filedata: String)
private data class GcgnNgsFileBody(val seqno: String, val gubun: String, val filename: String, val filepath: String)
private data class GcgnExtensionBody(val code: String, val name: String, val value: String)

private data class GcgnResultItemBody(
    val reqno: String,
    val itemcd: String,
    val textresult: String?,
    val ctextresult: String?,
    val inputdate: String,
    val inputid: String,
    val files: List<GcgnFileBody>,
    val ngsfiles: List<GcgnNgsFileBody>,
    val extensions: List<GcgnExtensionBody>
)

private data class GcgnGenomeResultBody(
    val account: GcgnAccount,
    val results: List<GcgnResultItemBody>
)

private data class GcgnImageResultItemBody(
    val reqno: String,
    val itemcd: String,
    val files: List<GcgnFileBody>
)

private data class GcgnGenomeImageResultBody(
    val account: GcgnAccount,
    @JsonProperty("result")
    val result: GcgnImageResultItemBody
)

private data class GcgnFileResultItemBody(
    val reqno: String,
    val itemcd: String,
    val seqno: String,
    val gubun: String,
    val filename: String,
    val filepath: String
)

private data class GcgnGenomeFileResultBody(
    val account: GcgnAccount,
    val results: List<GcgnFileResultItemBody>
)

private data class GcgnApiResponse(val code: Int, val message: String?)

// ──────────────────────────────────────────────────────────────────────

@Component
class GcgnServiceClient(
    webClientBuilder: WebClient.Builder,
    private val gcgnProperties: GcgnProperties
) : GcgnServicePort {

    private val client: WebClient = webClientBuilder.baseUrl(gcgnProperties.testUrl).build()
    private val objectMapper = jacksonObjectMapper()

    // ── RSA 암호화 ──────────────────────────────────────────────────────

    /**
     * Microsoft XML RSA 공개키 형식의 Modulus/Exponent(Base64)로 평문을 RSA/ECB/PKCS1Padding 암호화 후
     * Base64 인코딩 문자열로 반환
     */
    private fun rsaEncrypt(plaintext: String): String {
        val modulusBytes = Base64.getDecoder().decode(gcgnProperties.rsaModulus)
        val exponentBytes = Base64.getDecoder().decode(gcgnProperties.rsaExponent)
        val modulus = BigInteger(1, modulusBytes)
        val exponent = BigInteger(1, exponentBytes)
        val keySpec = RSAPublicKeySpec(modulus, exponent)
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec)
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val bytes = plaintext.toByteArray(Charsets.UTF_8)

        val keySize = (modulus.bitLength() + 7) / 8
        val maxBlockSize = keySize - 11

        val output = ByteArrayOutputStream()
        var offset = 0
        while (offset < bytes.size) {
            val length = minOf(maxBlockSize, bytes.size - offset)
            output.write(cipher.doFinal(bytes.copyOfRange(offset, offset + length)))
            offset += length
        }
        return Base64.getEncoder().encodeToString(output.toByteArray())
    }

    private fun encryptedAccount(): GcgnAccount =
        GcgnAccount(id = rsaEncrypt(gcgnProperties.accountId), pwd = rsaEncrypt(gcgnProperties.accountPwd))

    // ── 에러 처리 ──────────────────────────────────────────────────────

    private fun handleHttpError(response: org.springframework.web.reactive.function.client.ClientResponse): Mono<Throwable> {
        return response.bodyToMono(String::class.java).flatMap { body ->
            val message = try {
                val node: JsonNode = objectMapper.readTree(body)
                node.get("message")?.asText() ?: node.get("detail")?.asText() ?: body
            } catch (e: Exception) { body }
            Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), message))
        }
    }

    private fun checkApiResponse(response: GcgnApiResponse, api: String) {
        if (response.code != 0) {
            throw ExternalServiceException(
                HttpStatus.BAD_GATEWAY,
                "GCLabs $api 오류 code=${response.code}, message=${response.message}"
            )
        }
    }

    // ── GcgnFileData → GcgnFileBody 변환 ───────────────────────────────

    private fun GcgnFileData.toBody() = GcgnFileBody(filename = filename, filedata = filedata)

    // ── 포트 구현 ──────────────────────────────────────────────────────

    override suspend fun submitGenomeResult(command: GcgnGenomeResultCommand) {
        val encryptedReqno = rsaEncrypt(command.reqno)
        val body = GcgnGenomeResultBody(
            account = encryptedAccount(),
            results = listOf(
                GcgnResultItemBody(
                    reqno = encryptedReqno,
                    itemcd = command.itemcd,
                    textresult = command.textresult,
                    ctextresult = command.ctextresult,
                    inputdate = command.inputdate,
                    inputid = command.inputid,
                    files = command.files.map { it.toBody() },
                    ngsfiles = command.ngsfiles.map { GcgnNgsFileBody(it.seqno, it.gubun, it.filename, it.filepath) },
                    extensions = command.extensions.map { GcgnExtensionBody(it.code, it.name, it.value) }
                )
            )
        )
        if (gcgnProperties.debugLog) {
            val logBody = body.copy(
                results = body.results.map { r ->
                    r.copy(
                        files = r.files.map { it.copy(filedata = "[${it.filedata.length} chars]") }
                    )
                }
            )
            logger.info { "GenomeResult 전송 시작: ${objectMapper.writeValueAsString(logBody)}" }
        }
        val response = client.post()
            .uri("/GenomeResult")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .retrieve()
            .onStatus({ it.isError }, ::handleHttpError)
            .bodyToMono(GcgnApiResponse::class.java)
            .awaitSingle()
        checkApiResponse(response, "GenomeResult")
        logger.info { "GenomeResult 전송 완료: reqno=${command.reqno}, itemcd=${command.itemcd}" }
    }

    override suspend fun submitGenomeImageResult(command: GcgnGenomeImageResultCommand) {
        val encryptedReqno = rsaEncrypt(command.reqno)
        val body = GcgnGenomeImageResultBody(
            account = encryptedAccount(),
            result = GcgnImageResultItemBody(
                reqno = encryptedReqno,
                itemcd = command.itemcd,
                files = command.files.map { it.toBody() }
            )
        )
        if (gcgnProperties.debugLog) {
            val logBody = body.copy(
                result = body.result.copy(
                    files = body.result.files.map { it.copy(filedata = "[${it.filedata.length} chars]") }
                )
            )
            logger.info { "GenomeImageResult 전송 시작: ${objectMapper.writeValueAsString(logBody)}" }
        }
        val response = client.post()
            .uri("/GenomeImageResult")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .retrieve()
            .onStatus({ it.isError }, ::handleHttpError)
            .bodyToMono(GcgnApiResponse::class.java)
            .awaitSingle()
        checkApiResponse(response, "GenomeImageResult")
        logger.info { "GenomeImageResult 전송 완료: reqno=${command.reqno}, itemcd=${command.itemcd}" }
    }

    override suspend fun submitGenomeFileResult(command: GcgnGenomeFileResultCommand) {
        val encryptedReqno = rsaEncrypt(command.reqno)
        val reqDate = command.reqno.take(8)
        val body = GcgnGenomeFileResultBody(
            account = encryptedAccount(),
            results = command.fileItems.map { item ->
                val ext = item.gubun.lowercase().ifBlank { item.filename.substringAfterLast('.', "file") }
                GcgnFileResultItemBody(
                    reqno = encryptedReqno,
                    itemcd = command.itemcd,
                    seqno = item.seqno,
                    gubun = item.gubun,
                    filename = "${command.itemcd}_${reqDate}_${item.seqno}.$ext",
                    filepath = item.filepath
                )
            }
        )
        if (gcgnProperties.debugLog) {
            logger.info { "GenomeFileResult 전송 시작: reqno=${command.reqno}, itemcd=${command.itemcd}, fileItems=${command.fileItems.size}, body=${objectMapper.writeValueAsString(body)}" }
        }
        val response = client.post()
            .uri("/GenomeFileResult")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .retrieve()
            .onStatus({ it.isError }, ::handleHttpError)
            .bodyToMono(GcgnApiResponse::class.java)
            .awaitSingle()
        checkApiResponse(response, "GenomeFileResult")
        logger.info { "GenomeFileResult 전송 완료: reqno=${command.reqno}, itemcd=${command.itemcd}" }
    }
}
