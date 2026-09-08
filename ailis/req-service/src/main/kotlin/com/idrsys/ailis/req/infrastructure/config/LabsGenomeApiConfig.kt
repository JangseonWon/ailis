package com.idrsys.ailis.req.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "labs.genome-api")
class LabsGenomeApiConfig {
    lateinit var url: String
}
