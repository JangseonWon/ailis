package com.greencross.lis

import com.greencross.lis.r2dbc.SampleRepository
import com.greencross.lis.r2dbc.TestRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.FileSystemResource
import org.springframework.http.HttpHeaders
import org.springframework.http.codec.multipart.FilePart
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.router
import reactor.core.publisher.Mono
import java.io.File
import java.net.URLEncoder
import java.time.LocalDateTime
import java.util.logging.Logger

@Configuration
open class Router(
    private val repo: SampleRepository,
    private val testRepo: TestRepository
) {
    private val Log = Logger.getLogger("")
    private val tmp: File = File("/data/lis");
    @Bean
    open fun route() = router {
        POST("/samples/{id}/services/{code}/files/{file:.+}", ::upload)     // BI: 파일 업로드
        GET("/samples/{id}/services/{code}/files/{file:.+}", ::download)    // 재단 고객: 파일 다운로드
    }
    private fun upload(req: ServerRequest): Mono<ServerResponse> {
        val id = req.pathVariable("id")
        val prefix = id.substring(0, 8)
        val code = req.pathVariable("code")
        val fileName = req.pathVariable("file")
        val ext = fileName.substring(fileName.lastIndexOf(".")+1)
        tmp.resolve(prefix).resolve(id+code).mkdirs()
        val dest = tmp.resolve(prefix).resolve(id+code).resolve(fileName)

        return repo.findById(id.toLong())
            .map { it.remark }  // 재단 검사 코드
            .flatMap {
                val n = dest.parentFile.listFiles()!!.size
                val url = "https://download.gcgenome.com/samples/{id}/services/{code}/files/{file}"
                    .replace("{id}", id)
                    .replace("{code}", code)
                    .replace("{file}", fileName)
                // 재단 검사코드로 변환
                codeToLabs(LocalDateTime.now(), code).flatMap { labsCode ->
                    println("GenomeCode: $code, Labs Code: $labsCode")
                    Api.link(it.toLong(), labsCode, n + 1, ext, fileName, url, "LIMS")
                }
            }.doOnSuccess{ Log.info("Sent to Labs:$it.") }
            // 파일을 디스크에 저장
            .then(transfer(req, dest))
            .then(ServerResponse.ok().build())
            // .switchIfEmpty(ServerResponse.noContent()::build)
    }
    private fun transfer(req: ServerRequest, dest: File): Mono<Void> {
        return req.multipartData()
            .mapNotNull { it.getFirst("file") }
            .cast(FilePart::class.java)
            .flatMap { it.transferTo(dest) }
            .doOnSuccess { Log.info("File transfer complete.") }
    }
    private fun download(req: ServerRequest): Mono<ServerResponse> {
        val fileName = req.pathVariable("file")
        // key: 재단 사용자 인증정보
        val key = req.queryParam("key").orElse(null)
        val agent = req.headers().firstHeader("User-Agent")
        println("$fileName, $key, $agent")
        if(key!=null) return Api.auth(key).filter{ it }.flatMap {
            println("OK")
            val id = req.pathVariable("id")
            println(id)
            val prefix = id.substring(0, 8)
            val code = req.pathVariable("code")
            val file = tmp.resolve(prefix).resolve(id + code).resolve(fileName)
            val rsc = FileSystemResource(file.toPath())
            ServerResponse.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encode(agent, fileName) + "\"")
                .body(BodyInserters.fromResource(rsc))
        } else {
            throw RuntimeException()

            //////
            var auth = req.cookies().get("A")
            val id = req.pathVariable("id")
            val prefix = id.substring(0, 8)
            val code = req.pathVariable("code")
            val file = tmp.resolve(prefix).resolve(id + code).resolve(fileName)
            val rsc = FileSystemResource(file.toPath())
            return ServerResponse.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(BodyInserters.fromResource(rsc))
        }
    }
    private fun encode(agent: String?, fileName: String): String {
        return if(agent == null) {
            URLEncoder.encode(fileName, "UTF-8").replace("\\+".toRegex(), "%20")
        } else if(agent.contains("Edge")) {
            URLEncoder.encode(fileName, "UTF-8").replace("\\+".toRegex(), "%20")
        } else if (agent.contains("MSIE") || agent.contains("Trident")) {
            URLEncoder.encode(fileName, "UTF-8").replace("\\+".toRegex(), "%20")
        } else if (agent.contains("Chrome")) {
            String(fileName.toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)
        } else if (agent.contains("Opera")) {
            String(fileName.toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)
        } else if (agent.contains("Firefox")) {
            String(fileName.toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)
        } else URLEncoder.encode(fileName, "UTF-8").replace("\\+".toRegex(), "%20")
    }
    private fun codeToLabs(date: LocalDateTime, code: String): Mono<String> =
        testRepo.findByCodeLike("%-$code")
            .filter { it.effectiveDate <= date }
            .filter { it.expiryDate == null || it.expiryDate > date }
            .single().mapNotNull { it.labs }
}