package com.idrsys.ailis.exgateway.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "sftp.bi")
class SftpProperties {
    lateinit var host: String
    var port: Int = 22
    lateinit var username: String
    lateinit var password: String
    var basePath: String = "/biresultfile"
}
