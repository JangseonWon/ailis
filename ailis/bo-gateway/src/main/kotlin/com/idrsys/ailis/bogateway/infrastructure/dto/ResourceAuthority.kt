package com.idrsys.ailis.bogateway.infrastructure.dto

import org.springframework.http.HttpMethod

data class ResourceAuthority(
    val resourceUrl: String,
    val method: HttpMethod?,
    val depth: Int,
    val authorities: Set<String>
)
