package com.idrsys.ailis.fileserver.controller

import com.idrsys.ailis.fileserver.config.AppConfig
import com.idrsys.ailis.fileserver.service.GenomeAuthService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.core.io.FileSystemResource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import reactor.core.publisher.Mono
import java.net.URLEncoder
import java.nio.file.Path

private val logger = KotlinLogging.logger {}

@org.springframework.context.annotation.Configuration
class FileDownloadController(
    private val appConfig: AppConfig,
    private val genomeAuthService: GenomeAuthService,
) {
    @org.springframework.context.annotation.Bean
    fun routes() = org.springframework.web.reactive.function.server.router {
        GET("/samples/{id}/services/{code}/files/{file:.+}", ::download)
    }

    private fun download(req: ServerRequest): Mono<ServerResponse> {
        val id = req.pathVariable("id")
        val code = req.pathVariable("code")
        val fileName = req.pathVariable("file")
        val key = req.queryParam("key").orElse(null)
        val agent = req.headers().firstHeader("User-Agent")

        logger.debug { "Download request: id=$id, code=$code, file=$fileName, hasKey=${key != null}" }

        if (key == null) {
            return ServerResponse.status(HttpStatus.UNAUTHORIZED)
                .bodyValue(mapOf("message" to "key 파라미터가 필요합니다."))
        }

        return genomeAuthService.verify(key)
            .flatMap { authenticated ->
                if (!authenticated) {
                    return@flatMap ServerResponse.status(HttpStatus.FORBIDDEN)
                        .bodyValue(mapOf("message" to "인증에 실패했습니다."))
                }

                val prefix = id.substring(0, 8)
                val filePath = Path.of(appConfig.basePath, prefix, "$id$code", fileName)
                val file = filePath.toFile()

                if (!file.exists()) {
                    logger.warn { "파일 없음: $filePath" }
                    return@flatMap ServerResponse.notFound().build()
                }

                val resource = FileSystemResource(filePath)
                val encodedFileName = encodeFileName(agent, fileName)

                ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$encodedFileName\"")
                    .header(HttpHeaders.CONTENT_LENGTH, file.length().toString())
                    .body(BodyInserters.fromResource(resource))
            }
    }

    private fun encodeFileName(agent: String?, fileName: String): String {
        if (agent == null) {
            return URLEncoder.encode(fileName, "UTF-8").replace("+", "%20")
        }
        return if (agent.contains("Chrome") || agent.contains("Firefox") || agent.contains("Opera")) {
            String(fileName.toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)
        } else {
            URLEncoder.encode(fileName, "UTF-8").replace("+", "%20")
        }
    }
}
