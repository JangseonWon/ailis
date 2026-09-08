package com.gcgenome.alis.service.cassandra

import kotlinx.coroutines.future.await
import org.springframework.stereotype.Repository
import software.amazon.awssdk.core.async.AsyncResponseTransformer
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.model.GetObjectRequest

@Repository
class S3FileRepository(
    private val s3AsyncClient: S3AsyncClient,
) {

    suspend fun getFile(key: String, bucket: String): ByteArray{
        val request = GetObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .build()
        return s3AsyncClient.getObject(request, AsyncResponseTransformer.toBytes()).await().asByteArray()
    }
}