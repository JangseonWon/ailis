package com.greencross.lis

import org.springframework.http.ResponseEntity
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import java.math.BigInteger
import java.security.KeyFactory
import java.security.spec.RSAPublicKeySpec
import java.time.Duration
import java.util.*
import javax.crypto.Cipher


object Api {
    private val id = "admin"
    private val pwd = "!1234"
    private val modulus = "yR51en2VCQcWJoP8YADigQIN9PQBhyRXNcdVOrnyHu3hk6FCCPqxpjUO9i/lKCaoHnASXT9mBq2L//4Yua82UFAQDd0LLk1dEpLPCH7f+OuX6oMujdFckRsLLMU8L60qcOYXBI0XXVGITEbUStHuBwtaT1n47i/LUdUppidNeVU="
    private val exponent = "AQAB"
    private fun encode(text:String): String {
        val modulusByteArray = Base64.getDecoder().decode(modulus)
        val exponentByteArray = Base64.getDecoder().decode(exponent)
        val publicKeySpec = RSAPublicKeySpec(BigInteger(1, modulusByteArray), BigInteger(1, exponentByteArray))
        val factory = KeyFactory.getInstance("RSA")
        val cipher = Cipher.getInstance("RSA")
        cipher.init(Cipher.ENCRYPT_MODE, factory.generatePublic(publicKeySpec))
        val bytePlain = cipher.doFinal(text.toByteArray())
        return Base64.getEncoder().encodeToString(bytePlain)
    }
    val LINK_TEMPLATE =
        "<Body>" +
            "<account>" +
                "<id>{:id}</id>" +
                "<pwd>{:pwd}</pwd>" +
            "</account>" +
            "<results>" +
                "<result>" +
                    "<reqno>{:req}</reqno>" +
                    "<itemcd>{:code}</itemcd>" +
                    "<seqno>{:seq}</seqno>" +
                    "<gubun>{:ext}</gubun>" +
                    "<filename>{:name}</filename>" +
                    "<filepath>{:url}</filepath>" +
                    "<empno>{:user}</empno>" +
                "</result>" +
            "</results>" +
        "</Body>"
    fun link(_req: Long, code: String, seq: Int, ext: String, fileName: String, url: String, user: String): Mono<ResponseEntity<String>> {
        val id = encode(Api.id)
        val pwd = encode(Api.pwd)
        val req = encode(_req.toString())
        return WebClient.create()
                    .post()
            .uri("https://api-genome.nlis.gclabs.net/v1/GenomeFileResult")
            .bodyValue(LINK_TEMPLATE.replace("{:id}", id)
                .replace("{:pwd}", pwd)
                .replace("{:req}", req)
                .replace("{:code}", code)
                .replace("{:seq}", seq.toString())
                .replace("{:ext}", ext)
                .replace("{:name}", fileName)
                .replace("{:url}", url)
                .replace("{:user}", user))
            .retrieve()
            .toEntity(String::class.java)
            .timeout(Duration.ofSeconds(10))
    }
    private const val AUTH_TEMPLATE =
        "<Body>" +
            "<account>" +
                "<id>{:id}</id>" +
                "<pwd>{:pwd}</pwd>" +
            "</account>" +
            "<search>" +
                "<value>{:key}</value>" +
            "</search>" +
        "</Body>"
    fun auth(key: String): Mono<Boolean> {
        val id = encode(Api.id)
        val pwd = encode(Api.pwd)
        return WebClient.create("https://api-genome.nlis.gclabs.net/v1/GenomeAuth").post()
            .bodyValue(AUTH_TEMPLATE.replace("{:id}", id)
                .replace("{:pwd}", pwd)
                .replace("{:key}", key))
            .retrieve()
            .bodyToMono(String::class.java)
            .map {
                println(it)
                "OK".contentEquals(it)
            }.timeout(Duration.ofSeconds(10))
    }
}