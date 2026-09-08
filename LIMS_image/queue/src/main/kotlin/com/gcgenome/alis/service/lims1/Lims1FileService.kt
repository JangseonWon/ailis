package com.gcgenome.alis.service.lims1

import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class Lims1FileService {
    private val webclient = WebClient.builder().codecs { it.defaultCodecs().maxInMemorySize(1024 * 1024 * 100) }.build()

    suspend fun getFile(url : String) : ByteArray{
        return webclient.get().uri(url).retrieve().bodyToMono(ByteArray::class.java).awaitSingle()
    }
}