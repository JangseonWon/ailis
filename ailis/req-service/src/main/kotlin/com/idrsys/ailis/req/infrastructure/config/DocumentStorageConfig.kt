package com.idrsys.ailis.req.infrastructure.config

import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3AsyncClient
import java.net.URI
import java.time.Duration

private val logger = KotlinLogging.logger {}

/**
 * LIMS 문서 저장소(S3 호환) 설정.
 *
 * 대상은 Ceph RGW(OpenShift Data Foundation)이며 `s3.apps.gcgenome.com` 으로 접근한다.
 * 내부망이라 클라이언트가 직접 붙을 수 없으므로 이 서비스가 프록시 역할을 한다.
 *
 * 자격증명은 절대 설정 파일에 평문으로 넣지 않는다. k8s Secret 을 환경변수로 주입한다.
 */
@Component
@ConfigurationProperties(prefix = "app.doc-storage")
class DocumentStorageProperties {

    /** S3 호환 엔드포인트. 비어 있으면 저장소 기능이 비활성 상태로 간주한다. */
    var endpoint: String = ""

    /**
     * SigV4 서명에 쓰는 region.
     *
     * 실측 결과 Ceph RGW 는 region 값을 검증하지 않는다(us-east-1 / ap-northeast-2 모두 통과).
     * 다른 서비스 설정과 맞추려고 ap-northeast-2 를 기본값으로 둔다.
     */
    var region: String = "ap-northeast-2"

    var accessKey: String = ""
    var secretKey: String = ""

    /** 기본 버킷. LIMS 가 payload 에 버킷을 주지 않을 때의 fallback 이자 허용 목록의 기본값이다. */
    var bucket: String = ""

    /**
     * 허용 버킷 화이트리스트.
     *
     * 비워두면 [bucket] 하나만 허용한다. 임의 버킷을 등록해 우리 서비스를
     * 다른 버킷의 프록시로 쓰는 것을 막기 위한 장치다.
     */
    var allowedBuckets: List<String> = emptyList()

    /**
     * 허용 확장자.
     *
     * 뷰어가 "PDF 안의 JPEG 추출"을 전제하므로 예상 밖 포맷이 들어오면 화면이 깨진다.
     * 실측상 대상 파일은 전수 pdf 이므로 pdf 를 기본값으로 두고, 필요 시 설정으로 넓힌다.
     */
    var allowedExtensions: List<String> = listOf("pdf", "jpg", "jpeg", "png")

    /** 이미지 추출·다운로드 시 허용하는 최대 객체 크기. 대용량 객체로 힙이 터지는 것을 막는다. */
    var maxObjectSizeBytes: Long = 30L * 1024 * 1024

    /** S3 API 호출 타임아웃. 기본값에 의존하면 장애 시 커넥션을 오래 점유한다. */
    var apiCallTimeoutSeconds: Long = 20

    /** path-style 접근 사용 여부. Ceph RGW 는 path-style 로 붙는다. */
    var pathStyleAccess: Boolean = true

    fun isConfigured(): Boolean = endpoint.isNotBlank()

    /**
     * 자격증명이 주입되었는지.
     *
     * 미설정이면 AWS SDK 의 기본 credential chain 으로 폴백하는데,
     * 그 경우 호출 시점에 "Unable to load credentials from any of the providers in the chain..."
     * 이라는 긴 SDK 메시지가 나와 원인을 알기 어렵다.
     * 그래서 어댑터가 호출 전에 이 값을 확인해 원인을 명시한 오류를 던진다.
     */
    fun isCredentialsConfigured(): Boolean =
        accessKey.isNotBlank() && secretKey.isNotBlank()

    /** 화이트리스트가 비어 있으면 기본 버킷만 허용한다. */
    fun resolveAllowedBuckets(): Set<String> =
        if (allowedBuckets.isNotEmpty()) allowedBuckets.toSet()
        else setOfNotNull(bucket.takeIf { it.isNotBlank() })
}

@Configuration
class DocumentStorageConfig(
    private val properties: DocumentStorageProperties
) {

    /**
     * 문서 저장소 전용 S3 클라이언트.
     *
     * 빈 이름을 명시하는 이유
     *   kowebflux-lib 의 ReactiveUploadAutoConfiguration 도 조건에 따라 S3AsyncClient 를 만든다.
     *   req-service 는 그 업로드 기능을 쓰지 않지만, 나중에 켜졌을 때 타입 충돌로
     *   기동이 깨지지 않도록 이름을 분리하고 주입 지점에서 @Qualifier 로 지정한다.
     */
    @Bean("documentStorageS3Client")
    fun documentStorageS3Client(): S3AsyncClient {
        val credentialsProvider: AwsCredentialsProvider =
            if (properties.accessKey.isNotBlank() && properties.secretKey.isNotBlank()) {
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(properties.accessKey, properties.secretKey)
                )
            } else {
                // 키가 주입되지 않은 환경(로컬 등)에서도 기동은 되게 한다.
                // 다만 이 상태로 호출하면 SDK 가 긴 credential chain 오류를 내므로,
                // 어댑터가 호출 전에 isCredentialsConfigured() 로 걸러 원인을 명시한다.
                logger.warn {
                    "[DOC-STORAGE] 자격증명 미설정 - 문서 조회가 동작하지 않는다. " +
                        "DOC_S3_ACCESS_KEY / DOC_S3_SECRET_KEY 환경변수를 확인할 것 " +
                        "(app.doc-storage.access-key / secret-key)"
                }
                DefaultCredentialsProvider.create()
            }

        val builder = S3AsyncClient.builder()
            .region(Region.of(properties.region))
            .credentialsProvider(credentialsProvider)
            .forcePathStyle(properties.pathStyleAccess)
            .overrideConfiguration(
                ClientOverrideConfiguration.builder()
                    .apiCallTimeout(Duration.ofSeconds(properties.apiCallTimeoutSeconds))
                    .build()
            )

        if (properties.isConfigured()) {
            builder.endpointOverride(URI.create(properties.endpoint))
            logger.info {
                "[DOC-STORAGE] S3 클라이언트 초기화 endpoint=${properties.endpoint} " +
                    "region=${properties.region} pathStyle=${properties.pathStyleAccess}"
            }
        } else {
            logger.warn { "[DOC-STORAGE] endpoint 미설정 - 문서 저장소 조회가 동작하지 않는다" }
        }

        return builder.build()
    }
}
