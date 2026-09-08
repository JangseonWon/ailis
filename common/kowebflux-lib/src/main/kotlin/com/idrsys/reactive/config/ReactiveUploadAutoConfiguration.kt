package com.idrsys.reactive.config

import com.idrsys.reactive.upload.ReactiveFileUploader
import com.idrsys.reactive.upload.ReactiveS3Uploader
import com.idrsys.reactive.upload.ReactiveUploader
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.S3AsyncClientBuilder
import java.net.URI

/**
 * Reactive 파일 업로드 설정 속성
 *
 * application.yml 설정 예시:
 * ```yaml
 * comm-on:
 *   reactive:
 *     upload:
 *     enabled: true
 *     upload-root: /uploads
 *     uploader-type: file  # "file" (로컬) 또는 "s3" (AWS S3)
 *     s3:
 *       region: ap-northeast-2
 *       access-key: your-access-key  # 선택사항
 *       secret-key: your-secret-key  # 선택사항
 * ```
 */
@ConfigurationProperties(prefix = "comm-on.reactive.upload")
data class ReactiveUploadProperties(
    var enabled: Boolean = true,
    var uploadRoot: String = "/uploads",
    var subPaths: Map<String, String> = mapOf(),
    var uploaderType: String = "file",  // "file" 또는 "s3"
    var s3: S3Properties = S3Properties()
) {
    data class S3Properties(
        var region: String = "ap-northeast-2",
        var accessKey: String? = null,
        var secretKey: String? = null,
        var bucket: String? = null,
        var secureBucket: String? = null,
        var endpointUrl: String? = null
    )
}

/**
 * Reactive 파일 업로드 Auto-configuration
 *
 * 등록되는 Bean:
 * - ReactiveFileUploader: 로컬 파일시스템 기반 업로더 (uploader-type=file)
 * - ReactiveS3Uploader: S3 기반 업로더 (uploader-type=s3)
 * - S3AsyncClient: AWS S3 비동기 클라이언트 (S3 업로더 사용 시)
 */
@Configuration
@EnableConfigurationProperties(ReactiveUploadProperties::class)
@ConditionalOnProperty(
    prefix = "comm-on.reactive.upload",
    name = ["enabled"],
    havingValue = "true"
)
class ReactiveUploadAutoConfiguration(
    private val properties: ReactiveUploadProperties
) {
    private val logger = LoggerFactory.getLogger(ReactiveUploadAutoConfiguration::class.java)

    @Bean
    @ConditionalOnProperty(
        prefix = "comm-on.reactive.upload",
        name = ["uploader-type"],
        havingValue = "file",
        matchIfMissing = true
    )
    @ConditionalOnMissingBean(name = ["reactiveFileUploader"])
    fun reactiveFileUploader(): ReactiveUploader {
        logger.info("Reactive File Uploader 초기화: uploadRoot={}", properties.uploadRoot)
        return ReactiveFileUploader(properties.uploadRoot)
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "comm-on.reactive.upload",
        name = ["uploader-type"],
        havingValue = "s3"
    )
    @ConditionalOnMissingBean(name = ["reactiveS3Uploader"])
    fun reactiveS3Uploader(s3AsyncClient: S3AsyncClient): ReactiveUploader {
        logger.info("Reactive S3 Uploader 초기화: uploadRoot={}, region={}",
            properties.uploadRoot, properties.s3.region)
        return ReactiveS3Uploader(s3AsyncClient, properties.uploadRoot)
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "comm-on.reactive.upload",
        name = ["uploader-type"],
        havingValue = "s3"
    )
    @ConditionalOnMissingBean
    fun s3AsyncClient(): S3AsyncClient {
        val s3Properties = properties.s3

        val credentialsProvider: AwsCredentialsProvider = if (
            !s3Properties.accessKey.isNullOrEmpty() &&
            !s3Properties.secretKey.isNullOrEmpty()
        ) {
            logger.info("S3AsyncClient 초기화: Custom credentials 사용")
            val credentials = AwsBasicCredentials.create(
                s3Properties.accessKey,
                s3Properties.secretKey
            )
            StaticCredentialsProvider.create(credentials)
        } else {
            logger.info("S3AsyncClient 초기화: Default credentials chain 사용")
            DefaultCredentialsProvider.create()
        }

        val builder: S3AsyncClientBuilder = S3AsyncClient.builder()
            .region(Region.of(s3Properties.region))
            .credentialsProvider(credentialsProvider)

        if (!s3Properties.endpointUrl.isNullOrEmpty()) {
            logger.info("S3AsyncClient 초기화: Custom endpoint 사용 - {}", s3Properties.endpointUrl)
            builder.endpointOverride(URI.create(s3Properties.endpointUrl))
        }

        return builder.build()
    }
}
