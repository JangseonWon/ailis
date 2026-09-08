package com.idrsys.ailis.fileserver.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "app")
class AppConfig {
    /** 파일 저장 루트 경로 (예: D:/TEST/ailis-storage/ailis-prod/ailis-upload-pvc/biresultfile) */
    var basePath: String = ""

    /** Labs GenomeAuth API URL */
    var genomeAuthUrl: String = "https://api-genome.nlis.gclabs.net/v1/GenomeAuth"

    /** Labs 계정 ID (RSA 암호화 전 원문) */
    var labsId: String = "admin"

    /** Labs 계정 PWD (RSA 암호화 전 원문) */
    var labsPwd: String = ""
}
