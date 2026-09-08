package com.idrsys.ailis.datacoll.adapter.kafka.event

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.dto.ActionLogDto
import com.idrsys.ailis.datacoll.application.usecase.ActionLogUseCase
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component

@Component
class ActionLogEventHandler(private val actionLogUseCase: ActionLogUseCase, private val mapper: ObjectMapper) {
    private val log = KotlinLogging.logger { }

    suspend fun onApiCalled(ev: DomainEvent) {
        log.info { "ActionLogApiCalled: $ev" }
        val actionLog = mapper.readValue(ev.body, ActionLogDto::class.java)
        actionLogUseCase.saveActionLog(actionLog)
    }
}
