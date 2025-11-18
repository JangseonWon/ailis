package com.idrsys.ailis.base.domain.enums

import com.idrsys.reactive.upload.UploadType

enum class BucketType(private val code: String) {
    PUBLIC("PUBLIC"),
    SECURE("SECURE"),
}

enum class AttachedFileType(private val typeName: String, private val bucketType: BucketType) {
    // 공지사항
    NOTICE("공지사항 첨부파일", BucketType.PUBLIC),
    CUST_CONTRACT("고객 계약서", BucketType.SECURE),
    ;

    fun getBucketType(): BucketType = this.bucketType

    fun isSecureBucket(): Boolean = this.bucketType == BucketType.SECURE

    fun toUploadType(bucketName: String, savePath: String): UploadType {
        return object : UploadType {
            override val name: String = this@AttachedFileType.name
            override val bucketName: String = bucketName
            override val bucketNameWithDelimeter: String = ""
            override val savedPath: String = savePath
            override val isSecureBucket: Boolean = isSecureBucket()
        }
    }

}
