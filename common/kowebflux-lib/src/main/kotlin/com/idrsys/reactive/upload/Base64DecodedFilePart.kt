package com.idrsys.reactive.upload

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.reactor.mono
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DefaultDataBufferFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.codec.multipart.FilePart
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.nio.file.Files
import java.nio.file.Path
import java.util.*

/**
 * Base64로 인코딩된 문자열을 FilePart로 변환하는 유틸리티 클래스
 *
 * @param base64Content Base64로 인코딩된 파일 내용
 * @param fileName 파일명
 */
class Base64DecodedFilePart private constructor(
    private val fileContent: ByteArray,
    private val fileName: String,
    private val httpHeaders: HttpHeaders
) : FilePart {

    companion object {
        /**
         * Base64 문자열로부터 FilePart 생성
         *
         * @param base64Content Base64로 인코딩된 파일 내용
         * @param fileName 파일명
         * @return Base64DecodedFilePart 인스턴스
         */
        fun fromBase64(base64Content: String, fileName: String): Base64DecodedFilePart {
            if (fileName.isEmpty()) {
                throw InvalidFileException("filename cannot be null or empty")
            }

            val fileContent = try {
                Base64.getDecoder().decode(base64Content)
            } catch (ex: IllegalArgumentException) {
                throw InvalidFileException("Invalid Base64 content", ex)
            }

            val httpHeaders = HttpHeaders().apply {
                contentType = determineContentType(fileName)
                contentLength = fileContent.size.toLong()
            }

            return Base64DecodedFilePart(fileContent, fileName, httpHeaders)
        }

        /**
         * ByteArray로부터 FilePart 생성
         *
         * @param fileContent 파일 내용
         * @param fileName 파일명
         * @return Base64DecodedFilePart 인스턴스
         */
        fun fromBytes(fileContent: ByteArray, fileName: String): Base64DecodedFilePart {
            if (fileName.isEmpty()) {
                throw InvalidFileException("filename cannot be null or empty")
            }

            val httpHeaders = HttpHeaders().apply {
                contentType = determineContentType(fileName)
                contentLength = fileContent.size.toLong()
            }

            return Base64DecodedFilePart(fileContent, fileName, httpHeaders)
        }

        /**
         * 파일 확장자 기반 Content-Type 결정
         */
        private fun determineContentType(fileName: String): MediaType {
            val extIdx = fileName.lastIndexOf('.')
            val ext = if (extIdx >= 0 && (extIdx + 1) < fileName.length) {
                fileName.substring(extIdx + 1).lowercase()
            } else {
                ""
            }

            return when (ext) {
                "jpg", "jpeg" -> MediaType.IMAGE_JPEG
                "png" -> MediaType.IMAGE_PNG
                "gif" -> MediaType.IMAGE_GIF
                "pdf" -> MediaType.APPLICATION_PDF
                "json" -> MediaType.APPLICATION_JSON
                "xml" -> MediaType.APPLICATION_XML
                "txt" -> MediaType.TEXT_PLAIN
                "html", "htm" -> MediaType.TEXT_HTML
                "css" -> MediaType.parseMediaType("text/css")
                "js" -> MediaType.parseMediaType("application/javascript")
                "zip" -> MediaType.parseMediaType("application/zip")
                else -> MediaType.APPLICATION_OCTET_STREAM
            }
        }
    }

    override fun filename(): String = fileName

    override fun headers(): HttpHeaders = httpHeaders

    override fun content(): Flux<DataBuffer> {
        val dataBufferFactory = DefaultDataBufferFactory()
        val dataBuffer = dataBufferFactory.wrap(fileContent)
        return Flux.just(dataBuffer)
    }

    override fun transferTo(dest: Path): Mono<Void> {
        return mono(Dispatchers.IO) {
            Files.write(dest, fileContent)
            null
        }
    }

    override fun name(): String = "file"

    /**
     * 파일이 비어있는지 확인
     */
    fun isEmpty(): Boolean = fileContent.isEmpty()

    /**
     * 파일 크기 반환
     */
    fun getSize(): Long = fileContent.size.toLong()

    /**
     * 파일 내용을 ByteArray로 반환
     */
    fun getBytes(): ByteArray = fileContent

    /**
     * Content-Type 반환
     */
    fun getContentType(): String? = httpHeaders.contentType?.toString()
}
