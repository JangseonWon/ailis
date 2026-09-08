package com.gcgenome.alis.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.gcgenome.alis.service.configuration.AlisConfigParams
import org.springframework.stereotype.Component
import java.io.File

@Component
class QueueSerializer(
    alisConfigParams: AlisConfigParams,
    private val objectMapper: ObjectMapper
) {
    val queueFile = File(alisConfigParams.`serialized-queue-dir` + "/alis-sender-queue")
    init {
        queueFile.setWritable(true)
    }

    @Synchronized
    fun writeQueue(queue : List<Pair<Int,Long>>){
        queueFile.writeText(objectMapper.writeValueAsString(queue))
    }
}