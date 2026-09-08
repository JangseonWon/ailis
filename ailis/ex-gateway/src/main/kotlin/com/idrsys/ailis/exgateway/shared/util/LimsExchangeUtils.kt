package com.idrsys.ailis.exgateway.shared.util

import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import org.springframework.web.server.ServerWebExchange

fun ServerWebExchange.extractLimsUpdater(): String {
    val clientInfo = attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
        as? ApiKeyAuthenticationFilter.ClientInfo
    return clientInfo?.organizationSerial ?: "LIMS"
}
