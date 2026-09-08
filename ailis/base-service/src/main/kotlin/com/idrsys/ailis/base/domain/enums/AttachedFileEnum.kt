package com.idrsys.ailis.base.domain.enums

import com.idrsys.reactive.upload.UploadType

enum class BucketType(private val code: String) {
    PUBLIC("PUBLIC"),
    SECURE("SECURE"),
}

enum class AttachedFileType(private val typeName: String, private val bucketType: BucketType) {
    // 공지사항
    NOTICE("공지사항 첨부파일", BucketType.PUBLIC),
    CUST("고객관리 추가정보", BucketType.SECURE),
    CUST_CONTRACT("고객관리 계약", BucketType.SECURE),
    TST_CONTENT("검사기준정보", BucketType.PUBLIC),
    REQ_DOC("검사의뢰 의뢰서류", BucketType.SECURE),
    REQ_EXCEL("검사의뢰 엑셀 접수", BucketType.SECURE),
    RST_DOC("결과서", BucketType.SECURE),
    LIMS_PDF("LIMS 결과 PDF", BucketType.SECURE),
    LIMS_PAGE_IMAGE("LIMS 페이지별 이미지", BucketType.SECURE),
    LIMS_MERGED_IMAGE("LIMS 통이미지", BucketType.SECURE),
    IMED_AGR("i-MED 동의서", BucketType.SECURE),
    IMED_REQ("i-MED 의뢰서", BucketType.SECURE),
    IMED_ETC("i-MED 기타 문서", BucketType.SECURE),
    SPCM("검체종류", BucketType.SECURE),
    SMS("SMS 첨부 이미지", BucketType.SECURE),
    ;

    fun getBucketType(): BucketType = this.bucketType

    fun isSecureBucket(): Boolean = this.bucketType == BucketType.SECURE

    /**
     * 가변 폴더 경로를 지원하는 toUploadType 메소드
     *
     * @param bucketName S3 버킷 이름
     * @param savePath 저장 경로 템플릿 (예: /LabRegFile/ReportPublish/{tst_cd}/{yyyy}/{mmdd})
     * @param pathParams 경로 템플릿의 동적 파라미터 (예: ["tst_cd" to "LAB001"]), 기본값 null
     * @return UploadType 객체
     *
     * 자동 치환되는 고정 템플릿 변수:
     * - {yyyy}: 현재 연도 (4자리)
     * - {mmdd}: 현재 월일 (4자리, 예: 0115)
     *
     * 동적 템플릿 변수:
     * - pathParams의 key와 일치하는 {key} 형태의 플레이스홀더를 value로 치환
     * - pathParams에 없는 플레이스홀더가 남아있으면 예외 발생
     */
    fun toUploadType(bucketName: String, savePath: String, pathParams: Map<String, String>? = null): UploadType {
        val resolvedPath = resolvePath(savePath, pathParams)
        return object : UploadType {
            override val name: String = this@AttachedFileType.name
            override val bucketName: String = bucketName
            override val bucketNameWithDelimeter: String = ""
            override val savedPath: String = resolvedPath
            override val isSecureBucket: Boolean = isSecureBucket()
        }
    }

    /**
     * 경로 템플릿의 플레이스홀더를 실제 값으로 치환
     */
    private fun resolvePath(pathTemplate: String, pathParams: Map<String, String>?): String {
        var resolved = pathTemplate

        // 1. 고정 템플릿 변수 자동 치환 (yyyy, mmdd)
        val now = java.time.LocalDateTime.now()
        val yyyy = now.year.toString()
        val mmdd = now.format(java.time.format.DateTimeFormatter.ofPattern("MMdd"))

        resolved = resolved.replace("{yyyy}", yyyy)
        resolved = resolved.replace("{mmdd}", mmdd)

        // 2. 동적 파라미터 치환
        pathParams?.forEach { (key, value) ->
            resolved = resolved.replace("{$key}", value)
        }

        // 3. 치환되지 않은 플레이스홀더가 남아있는지 확인
        val remainingPlaceholders = Regex("\\{([^}]+)}").findAll(resolved).map { it.groupValues[1] }.toList()
        require(remainingPlaceholders.isEmpty()) {
            "필수 경로 파라미터가 제공되지 않았습니다: ${remainingPlaceholders.joinToString(", ")}. " +
                "경로 템플릿: $pathTemplate"
        }

        return resolved
    }

}
