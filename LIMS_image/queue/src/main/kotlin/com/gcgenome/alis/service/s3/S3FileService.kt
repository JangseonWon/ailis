package com.gcgenome.alis.service.cassandra

import org.springframework.stereotype.Service

@Service
class S3FileService(private val s3Repo : S3FileRepository){
    private val regex = Regex("^s3://(.+?)/(.+)\$")
    suspend fun getFile(fileId: String): ByteArray {
        val groups = regex.find(fileId)!!.groupValues
        val (bucket, key) = groups[1] to groups[2]
        return s3Repo.getFile(key, bucket)
    }

    fun isS3Key(key: String) = key.matches(regex)

}