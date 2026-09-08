package com.idrsys.ailis.req.adapter.storage

import com.idrsys.ailis.req.application.required.storage.DocumentStoragePort
import com.idrsys.ailis.req.application.required.storage.StoredObjectInfo
import com.idrsys.ailis.req.infrastructure.config.DocumentStorageProperties
import com.idrsys.ailis.req.shared.exception.DocumentStorageException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.future.await
import kotlinx.coroutines.reactive.asFlow
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DefaultDataBufferFactory
import org.springframework.stereotype.Component
import software.amazon.awssdk.core.async.AsyncResponseTransformer
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.S3Exception

private val logger = KotlinLogging.logger {}

/**
 * S3(Ceph RGW) 읽기 전용 어댑터.
 *
 * 쓰기·삭제 연산을 제공하지 않는다. 버킷 소유자가 LIMS 이고 ARIS 는 소비자이기 때문이다.
 * 매핑이 해제되어도 S3 객체는 우리가 지우지 않는다.
 */
@Component
class S3DocumentStorageAdapter(
    @Qualifier("documentStorageS3Client")
    private val s3Client: S3AsyncClient,
    private val properties: DocumentStorageProperties
) : DocumentStoragePort {

    /**
     * 설정 누락을 호출 전에 걸러낸다.
     *
     * 자격증명이 비어 있으면 SDK 가 credential chain 전체를 훑은 뒤
     * "Unable to load credentials from any of the providers in the chain ..." 같은
     * 원인 파악이 어려운 메시지를 낸다. 실제 원인은 환경변수 누락이므로 그것을 직접 알려준다.
     */
    private fun assertConfigured() {
        if (!properties.isConfigured()) {
            throw DocumentStorageException(
                "문서 저장소 endpoint 가 설정되지 않았습니다. app.doc-storage.endpoint 를 확인하세요."
            )
        }
        if (!properties.isCredentialsConfigured()) {
            throw DocumentStorageException(
                "문서 저장소 자격증명이 설정되지 않았습니다. " +
                    "DOC_S3_ACCESS_KEY / DOC_S3_SECRET_KEY 환경변수를 확인하세요."
            )
        }
    }

    override suspend fun headObject(bucket: String, key: String, versionId: String?): StoredObjectInfo? {
        assertConfigured()

        val request = HeadObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .apply { if (!versionId.isNullOrBlank()) versionId(versionId) }
            .build()

        return try {
            val response = s3Client.headObject(request).await()
            StoredObjectInfo(
                contentLength = response.contentLength() ?: 0L,
                contentType = response.contentType(),
                versionId = response.versionId(),
                eTag = response.eTag()
            )
        } catch (ex: NoSuchKeyException) {
            // "객체 없음"은 정상 분기다. 호출측이 404 로 변환한다.
            null
        } catch (ex: S3Exception) {
            // HeadObject 는 본문이 없어 SDK 가 NoSuchKeyException 으로 못 바꾸는 경우가 있다.
            // 404 는 "없음", 그 밖의 상태코드는 접근 실패로 구분한다.
            if (ex.statusCode() == 404) {
                null
            } else {
                logger.error(ex) { "[DOC-STORAGE] headObject 실패 bucket=$bucket key=$key status=${ex.statusCode()}" }
                throw DocumentStorageException("문서 저장소 접근에 실패했습니다.", ex)
            }
        } catch (ex: Exception) {
            logger.error(ex) { "[DOC-STORAGE] headObject 실패 bucket=$bucket key=$key" }
            throw DocumentStorageException("문서 저장소 접근에 실패했습니다.", ex)
        }
    }

    override suspend fun getObjectBytes(bucket: String, key: String, versionId: String?): ByteArray {
        assertConfigured()

        val request = buildGetRequest(bucket, key, versionId)

        return try {
            s3Client.getObject(request, AsyncResponseTransformer.toBytes()).await().asByteArray()
        } catch (ex: NoSuchKeyException) {
            throw DocumentStorageException("문서 원본을 찾을 수 없습니다.", ex)
        } catch (ex: Exception) {
            logger.error(ex) { "[DOC-STORAGE] getObject(bytes) 실패 bucket=$bucket key=$key" }
            throw DocumentStorageException("문서 원본을 읽지 못했습니다.", ex)
        }
    }

    override fun getObjectAsFlow(bucket: String, key: String, versionId: String?): Flow<DataBuffer> = flow {
        assertConfigured()

        val request = buildGetRequest(bucket, key, versionId)
        val bufferFactory = DefaultDataBufferFactory()

        // toPublisher 를 쓰면 전체를 힙에 올리지 않고 청크 단위로 흘려보낼 수 있다.
        // 원본 다운로드처럼 가공이 없는 경로에서만 사용한다.
        val responsePublisher = try {
            s3Client.getObject(request, AsyncResponseTransformer.toPublisher()).await()
        } catch (ex: NoSuchKeyException) {
            throw DocumentStorageException("문서 원본을 찾을 수 없습니다.", ex)
        } catch (ex: Exception) {
            logger.error(ex) { "[DOC-STORAGE] getObject(stream) 실패 bucket=$bucket key=$key" }
            throw DocumentStorageException("문서 원본을 읽지 못했습니다.", ex)
        }

        responsePublisher.asFlow().collect { byteBuffer ->
            emit(bufferFactory.wrap(byteBuffer))
        }
    }

    private fun buildGetRequest(bucket: String, key: String, versionId: String?): GetObjectRequest =
        GetObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .apply { if (!versionId.isNullOrBlank()) versionId(versionId) }
            .build()
}
