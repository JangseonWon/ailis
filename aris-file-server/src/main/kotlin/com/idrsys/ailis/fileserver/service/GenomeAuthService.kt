package com.idrsys.ailis.fileserver.service

import com.idrsys.ailis.fileserver.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import java.math.BigInteger
import java.security.KeyFactory
import java.security.spec.RSAPublicKeySpec
import java.time.Duration
import java.util.*
import javax.crypto.Cipher

private val logger = KotlinLogging.logger {}

@Service
class GenomeAuthService(private val appConfig: AppConfig) {

    companion object {
        private const val RSA_MODULUS =
            "yR51en2VCQcWJoP8YADigQIN9PQBhyRXNcdVOrnyHu3hk6FCCPqxpjUO9i/lKCaoHnASXT9mBq2L//4Yua82UFAQDd0LLk1dEpLPCH7f+OuX6oMujdFckRsLLMU8L60qcOYXBI0XXVGITEbUStHuBwtaT1n47i/LUdUppidNeVU="
        private const val RSA_EXPONENT = "AQAB"

        private const val AUTH_TEMPLATE =
            "<Body>" +
                "<account>" +
                    "<id>{ID}</id>" +
                    "<pwd>{PWD}</pwd>" +
                "</account>" +
                "<search>" +
                    "<value>{KEY}</value>" +
                "</search>" +
            "</Body>"
    }

    private val webClient = WebClient.create()

    /**
     * Labs GenomeAuth API를 호출하여 key 유효성을 검증한다.
     * @return true면 인증 성공
     */
    fun verify(key: String): Mono<Boolean> {
        val encId = rsaEncrypt(appConfig.labsId)
        val encPwd = rsaEncrypt(appConfig.labsPwd)

        val body = AUTH_TEMPLATE
            .replace("{ID}", encId)
            .replace("{PWD}", encPwd)
            .replace("{KEY}", key)

        return webClient.post()
            .uri(appConfig.genomeAuthUrl)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(String::class.java)
            .map { response ->
                logger.debug { "GenomeAuth response: $response" }
                "OK".contentEquals(response)
            }
            .timeout(Duration.ofSeconds(10))
            .onErrorResume { e ->
                logger.error(e) { "GenomeAuth API 호출 실패" }
                Mono.just(false)
            }
    }

    private fun rsaEncrypt(plainText: String): String {
        val modulusBytes = Base64.getDecoder().decode(RSA_MODULUS)
        val exponentBytes = Base64.getDecoder().decode(RSA_EXPONENT)
        val spec = RSAPublicKeySpec(BigInteger(1, modulusBytes), BigInteger(1, exponentBytes))
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(spec)
        val cipher = Cipher.getInstance("RSA")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        return Base64.getEncoder().encodeToString(cipher.doFinal(plainText.toByteArray()))
    }
}
