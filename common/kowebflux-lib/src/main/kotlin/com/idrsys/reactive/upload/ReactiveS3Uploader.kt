package com.idrsys.reactive.upload

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.future.await
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.apache.commons.lang3.StringUtils
import org.slf4j.LoggerFactory
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.core.io.buffer.DefaultDataBufferFactory
import org.springframework.http.codec.multipart.FilePart
import reactor.core.publisher.Flux
import software.amazon.awssdk.core.async.AsyncRequestBody
import software.amazon.awssdk.core.async.AsyncResponseTransformer
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.model.*
import java.nio.ByteBuffer
import java.util.*

/**
 * AWS S3 기반 Reactive 파일 업로더 구현체
 *
 * AWS SDK v2의 S3AsyncClient를 사용하여 완전한 Non-blocking I/O를 지원합니다.
 *
 * @param s3AsyncClient AWS S3 비동기 클라이언트
 * @param uploadRoot S3 업로드 루트 경로 (prefix)
 */
class ReactiveS3Uploader(
    private val s3AsyncClient: S3AsyncClient,
    private val uploadRoot: String = ""
) : ReactiveUploader {

    private val logger = LoggerFactory.getLogger(ReactiveS3Uploader::class.java)

    override suspend fun upload(filePart: FilePart, uploadType: UploadType): AttachedFileDto {
        return try {
            val filename = filePart.filename()
            val ext = extractFileExtension(filename)
            val extWithDot = if (ext.isNullOrEmpty()) "" else ".$ext"

            // UUID + timestamp 기반 고유 파일명 생성
            val savedFileName = "${UUID.randomUUID()}-${System.currentTimeMillis()}$extWithDot"
            val savedPath = "${uploadType.savedPath}/$savedFileName"
            val s3Key = uploadRoot + savedPath

            // FilePart의 content를 ByteArray로 변환
            val contentBytes = collectFilePartContent(filePart)
            val contentLength = contentBytes.size.toLong()

            // S3 PutObjectRequest 생성
            val putObjectRequestBuilder = PutObjectRequest.builder()
                .bucket(uploadType.bucketName)
                .key(s3Key)
                .contentLength(contentLength)

            // Secure bucket 여부에 따라 ACL 설정
            val putObjectRequest = if (uploadType.isSecureBucket) {
                // Private bucket - ACL 설정 없음 (기본값 사용)
                putObjectRequestBuilder.build()
            } else {
                // Public bucket - PublicRead ACL 설정
                putObjectRequestBuilder
                    .acl(ObjectCannedACL.PUBLIC_READ)
                    .build()
            }

            // S3에 비동기 업로드
            s3AsyncClient.putObject(
                putObjectRequest,
                AsyncRequestBody.fromBytes(contentBytes)
            ).await()

            logger.debug("S3 파일 업로드 완료: bucket={}, key={}", uploadType.bucketName, s3Key)

            // DTO 생성
            AttachedFileDto(
                uploadType = uploadType,
                filePath = uploadType.savedPath,
                fileExtension = if (StringUtils.isNotEmpty(ext)) ext else null,
                orgFileName = filename,
                realFileName = savedFileName,
                fileSize = contentLength,
                mimeType = filePart.headers().contentType?.toString(),
                useYn = true
            )
        } catch (ex: Exception) {
            logger.error("S3 파일 업로드 실패: ${filePart.filename()}", ex)
            throw FileUploadException("S3 업로드 실패: ${filePart.filename()}", ex)
        }
    }

    override suspend fun deleteFile(dto: AttachedFileDto): Boolean {
        return try {
            val fullPath = "${dto.filePath}/${dto.realFileName}"
            val bucketName = dto.uploadType?.bucketName
                ?: throw InvalidFileException("UploadType이 null입니다.")

            // 파일 존재 여부 확인
            val exists = checkObjectExists(bucketName, fullPath)
            if (!exists) {
                logger.warn("삭제할 S3 객체가 존재하지 않습니다: bucket={}, key={}", bucketName, fullPath)
                return false
            }

            // S3 객체 삭제
            val deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fullPath)
                .build()

            s3AsyncClient.deleteObject(deleteRequest).await()
            logger.debug("S3 파일 삭제 완료: bucket={}, key={}", bucketName, fullPath)

            true
        } catch (ex: Exception) {
            logger.error("S3 파일 삭제 실패: ${dto.realFileName}", ex)
            throw FileDeleteException("S3 파일 삭제 실패: ${dto.realFileName}", ex)
        }
    }

    override suspend fun getObject(fullPath: String, bucketName: String): Flow<DataBuffer> {
        return try {
            // 파일 존재 여부 확인
            val exists = checkObjectExists(bucketName, fullPath)
            if (!exists) {
                throw FileNotFoundException("S3 객체가 존재하지 않습니다: bucket=$bucketName, key=$fullPath")
            }

            // S3 객체 조회
            val getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(fullPath)
                .build()

            // ResponseBytes로 받아서 Flow<DataBuffer>로 변환
            val responseBytes = s3AsyncClient.getObject(
                getObjectRequest,
                AsyncResponseTransformer.toBytes()
            ).await()

            val bytes = responseBytes.asByteArray()
            val dataBufferFactory = DefaultDataBufferFactory()

            // byte array를 Flow<DataBuffer>로 변환
            kotlinx.coroutines.flow.flow {
                val buffer = dataBufferFactory.wrap(bytes)
                emit(buffer)
            }
        } catch (ex: NoSuchKeyException) {
            throw FileNotFoundException("S3 객체가 존재하지 않습니다: bucket=$bucketName, key=$fullPath", ex)
        } catch (ex: Exception) {
            logger.error("S3 파일 읽기 실패: bucket=$bucketName, key=$fullPath", ex)
            throw FileReadException("S3 파일 읽기 실패: bucket=$bucketName, key=$fullPath", ex)
        }
    }

    /**
     * FilePart의 content를 ByteArray로 수집
     */
    private suspend fun collectFilePartContent(filePart: FilePart): ByteArray {
        val bufferList = mutableListOf<DataBuffer>()

        try {
            // Flux<DataBuffer>를 수집
            filePart.content().collectList().awaitSingleOrNull()?.let { buffers ->
                bufferList.addAll(buffers)
            }

            // DataBuffer들을 ByteArray로 병합
            val totalSize = bufferList.sumOf { it.readableByteCount() }
            val bytes = ByteArray(totalSize)
            var offset = 0

            bufferList.forEach { buffer ->
                val length = buffer.readableByteCount()
                buffer.read(bytes, offset, length)
                offset += length
            }

            return bytes
        } finally {
            // DataBuffer 해제 (메모리 누수 방지)
            bufferList.forEach { DataBufferUtils.release(it) }
        }
    }

    /**
     * S3 객체 존재 여부 확인
     */
    private suspend fun checkObjectExists(bucketName: String, key: String): Boolean {
        return try {
            val headRequest = HeadObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build()

            s3AsyncClient.headObject(headRequest).await()
            true
        } catch (ex: NoSuchKeyException) {
            false
        } catch (ex: Exception) {
            logger.error("S3 객체 존재 확인 실패: bucket=$bucketName, key=$key", ex)
            false
        }
    }

    /**
     * 파일 확장자 추출
     */
    private fun extractFileExtension(filename: String): String? {
        val extIdx = filename.lastIndexOf('.')
        return if (extIdx >= 0 && (extIdx + 1) < filename.length) {
            filename.substring(extIdx + 1)
        } else {
            null
        }
    }
}
