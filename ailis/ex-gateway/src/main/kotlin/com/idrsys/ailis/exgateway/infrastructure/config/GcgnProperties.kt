package com.idrsys.ailis.exgateway.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "gcgn")
class GcgnProperties {
    /** GCLabs Genome API 테스트 기본 URL (e.g. https://api-genome.stg.gclabs.net/V2) */
    lateinit var testUrl: String
    /** API 계정 ID (RSA 암호화 전 평문) */
    lateinit var accountId: String
    /** API 계정 비밀번호 (RSA 암호화 전 평문) */
    lateinit var accountPwd: String
    /** RSA 공개키 모듈러스 (Base64, Microsoft XML RSA Key 형식) */
    lateinit var rsaModulus: String
    /** RSA 공개키 지수 (Base64, 기본값 AQAB = 65537) */
    var rsaExponent: String = "AQAB"
    /** 요청 body 로깅 여부 (filedata 제외) */
    var debugLog: Boolean = false
}
