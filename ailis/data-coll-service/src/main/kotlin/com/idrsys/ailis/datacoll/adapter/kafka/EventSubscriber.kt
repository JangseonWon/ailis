package com.idrsys.ailis.datacoll.adapter.kafka

import com.idrsys.ailis.datacoll.adapter.kafka.event.ActionLogEventHandler
import com.idrsys.ailis.datacoll.adapter.kafka.event.BatchJobEventHandler
import com.idrsys.ailis.datacoll.adapter.kafka.event.LoginEventHandler
import com.idrsys.ailis.datacoll.domain.enums.RoutingKey
import com.idrsys.event.reactive.kafka.consumer.ConsumerTemplate
import com.idrsys.event.reactive.kafka.consumer.receive
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.springframework.stereotype.Component

@Component
class EventSubscriber(
    private val consumerTemplate: ConsumerTemplate,
    private val loginEventHandler: LoginEventHandler,
    private val actionLogEventHandler: ActionLogEventHandler,
    private val batchJobEventHandler: BatchJobEventHandler,
) {
    private val log = KotlinLogging.logger {}

    @PostConstruct
    fun receiveDomainEvent() {
        consumerTemplate.receive<DomainEvent>()
            .onEach { result ->
                // onFailure에 대해서는 consumerTemplate 에서 log 처리 하므로 여기서는 따로 처리하지 않는다.
                result.onSuccess {
                    when(it.routingKey) {
//                        RoutingKey.CREATED_RESOURCE.code -> baseEventHandler.createResourceSaga(it)
                        // BO Admin 로그인 성공 이력 생성
                        RoutingKey.LOGIN_ADMIN_SUCCEEDED.code ->
                            supervisorScope {
                                launch(CoroutineName("ADMIN_LOGIN_SUCCED")) {
                                    loginEventHandler.onAdminLoginSucceeded(it)
                                }
                            }

                        // BO Admin 로그인 실패 건 수 증가 처리
                        RoutingKey.LOGIN_ADMIN_FAILED.code ->
                            supervisorScope {
                                launch(CoroutineName("ADMIN_LOGIN_FAILED")) {
                                    loginEventHandler.onAdminLoginFailed(it)
                                }
                            }

                        RoutingKey.ACTIVE_LOG_API_CALLED.code ->
                            supervisorScope {
                                launch(CoroutineName("ACTIVE_LOG_API_CALLED")) {
                                    actionLogEventHandler.onApiCalled(it)
                                }
                            }

                        RoutingKey.RUN_BATCHJOB_REQED.code ->
                            supervisorScope {
                                launch(CoroutineName("RUN_BATCHJOB_REQED")) {
                                    batchJobEventHandler.onRunBatchJobRequested(it)
                                }
                            }

                        RoutingKey.BATCHJOB_SCHEDULE_REQED.code ->
                            supervisorScope {
                                launch(CoroutineName("BATCHJOB_SCHEDULE_REQED")) {
                                    batchJobEventHandler.onScheduleRequested(it)
                                }
                            }

                        RoutingKey.BATCHJOB_CANCEL_REQED.code ->
                            supervisorScope {
                                launch(CoroutineName("BATCHJOB_CANCEL_REQED")) {
                                    batchJobEventHandler.onCancelRequested(it)
                                }
                            }

                        // 알림 발송 요청
//                        RoutingKey.ALARM_QNA_REGISTERED.code ->
//                            supervisorScope {
//                                launch(CoroutineName("ALARM_QNA_REGISTERED")) {
//                                    alarmEventHandler.qnaRegistered(it)
//                                }
//                            }
//                        else -> log.warn("Unknown event : routingKey - ${it.routingKey}, entityType - ${it.entityType}")    // TODO - body에 대한 식별자도 추가해야 함.
                    }
                }
            }
            .launchIn(CoroutineScope(Dispatchers.IO))
    }
}
