package com.gcgenome.alis.service.configuration

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "alis.api")
class AlisConfigParams {
    lateinit var url : String
    lateinit var `content-type` : String
    lateinit var username : String
    lateinit var password : String
    var `serialized-queue-dir` : String = "/etc/lims"
}