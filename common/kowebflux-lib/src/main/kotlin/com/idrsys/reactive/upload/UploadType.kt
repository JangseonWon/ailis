package com.idrsys.reactive.upload

/**
 * 파일 업로드 타입 인터페이스
 *
 * 업로드 경로, 버킷 정보 등을 정의하는 인터페이스
 * Enum 클래스로 구현하여 사용할 수 있습니다.
 *
 * 사용 예시:
 * ```kotlin
 * enum class MyUploadType(
 *     override val name: String,
 *     override val savedPath: String,
 *     override val bucketName: String,
 *     override val bucketNameWithDelimeter: String,
 *     override val isSecureBucket: Boolean
 * ) : UploadType {
 *     PROFILE(
 *         name = "PROFILE",
 *         savedPath = "/profile",
 *         bucketName = "my-bucket",
 *         bucketNameWithDelimeter = "my-bucket/",
 *         isSecureBucket = false
 *     )
 * }
 * ```
 */
interface UploadType {
    /**
     * 업로드 타입명
     */
    val name: String

    /**
     * S3 버킷명
     */
    val bucketName: String

    /**
     * 구분자(/)가 포함된 버킷명
     */
    val bucketNameWithDelimeter: String

    /**
     * 저장 경로
     */
    val savedPath: String

    /**
     * Private 버킷 여부 (true: Private ACL, false: Public Read ACL)
     */
    val isSecureBucket: Boolean
}
