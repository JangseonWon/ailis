package com.gcgenome.alis.service

import com.gcgenome.alis.models.AlisResponse
import com.gcgenome.alis.models.Medium
import com.gcgenome.alis.models.RequestBundle
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.coRouter
import reactor.core.publisher.Flux

@Configuration
class AlisRouter(private val handler: AlisHandler) {
    @Bean
    fun restRouter() = coRouter{
        POST("/sync", contentType(MediaType("application", "json", Charsets.UTF_8)), ::synchronous)
        POST("/async", contentType(MediaType("application", "json", Charsets.UTF_8)), ::asynchronous)
    }

    suspend fun synchronous(request: ServerRequest): ServerResponse {
        val alisRequests = request.bodyToFlux(RequestBundle::class.java).asFlow().onEach { it.medium = Medium.REST }
        val responses = handler.restSyncProcess(alisRequests)
        return ServerResponse.ok().body(Flux.fromIterable(responses), AlisResponse::class.java).awaitSingle()
    }

    suspend fun asynchronous(request: ServerRequest): ServerResponse {
        val alisRequests = request.bodyToFlux(RequestBundle::class.java).asFlow().onEach { it.medium = Medium.KAFKA } // REST으로 요청이 왔지만 결과는 KAFKA으로 전달
        handler.restAsyncProcess(alisRequests)
        return ServerResponse.ok().build().awaitSingle()
    }
}
