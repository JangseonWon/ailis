package com.idrsys.ailis.req.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "labs.api")
class LabsApiConfig {
    lateinit var url: String
    lateinit var id: String
    lateinit var pwd: String
}
