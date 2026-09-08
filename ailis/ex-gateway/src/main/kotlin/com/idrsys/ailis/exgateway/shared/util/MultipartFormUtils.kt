package com.idrsys.ailis.exgateway.shared.util

import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpStatus
import org.springframework.http.codec.multipart.FormFieldPart
import org.springframework.http.codec.multipart.Part
import org.springframework.web.server.ResponseStatusException

suspend fun Map<String, List<Part>>.extractTextPart(name: String): String {
    val part = this[name]?.firstOrNull()
        ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing form field: $name")
    return when (part) {
        is FormFieldPart -> part.value()
        else -> DataBufferUtils.join(part.content())
            .map { buffer ->
                try {
                    val bytes = ByteArray(buffer.readableByteCount())
                    buffer.read(bytes)
                    String(bytes, Charsets.UTF_8)
                } finally {
                    DataBufferUtils.release(buffer)
                }
            }
            .awaitSingle()
            .trim()
    }
}
