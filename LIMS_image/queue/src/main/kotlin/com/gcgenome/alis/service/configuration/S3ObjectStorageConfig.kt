package com.gcgenome.alis.service.configuration

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.http.async.SdkAsyncHttpClient
import software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.S3Configuration
import java.net.URI
import java.time.Duration

@Configuration
class S3ObjectStorageConfig(
    @Value("\${aws.s3.accessKey}") private val accessKey: String,
    @Value("\${aws.s3.secretKey}") private val secretKey: String,
    @Value("\${aws.s3.url}") private val storageEndPoint: String
) {
    @Bean
    fun s3Client(): S3AsyncClient {
        return S3AsyncClient.builder()
            .httpClient(sdkAsyncHttpClient())
            .region(Region.US_EAST_1)
            .credentialsProvider { AwsBasicCredentials.create(accessKey, secretKey) }
            .endpointOverride(URI.create(storageEndPoint))
            .forcePathStyle(true)
            .serviceConfiguration(s3Configuration()).build();
    }

    private fun sdkAsyncHttpClient(): SdkAsyncHttpClient {
        return NettyNioAsyncHttpClient.builder()
            .writeTimeout(Duration.ZERO)
            .maxConcurrency(8)
            .build()
    }

    private fun s3Configuration(): S3Configuration {
        return S3Configuration.builder()
            .checksumValidationEnabled(false)
            .chunkedEncodingEnabled(true)
            .build()
    }
}