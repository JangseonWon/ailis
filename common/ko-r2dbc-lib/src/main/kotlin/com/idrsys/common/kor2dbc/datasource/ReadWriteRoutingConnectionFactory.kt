package com.idrsys.common.kor2dbc.datasource

import org.springframework.r2dbc.connection.lookup.AbstractRoutingConnectionFactory
import org.springframework.transaction.reactive.TransactionSynchronizationManager
import reactor.core.publisher.Mono
import reactor.util.context.Context

class ReadWriteRoutingConnectionFactory : AbstractRoutingConnectionFactory() {

    companion object {
        const val DATASOURCE_TYPE_KEY = "DATASOURCE_TYPE"
        const val MASTER = "MASTER"
        const val SLAVE = "SLAVE"
    }

    override fun determineCurrentLookupKey(): Mono<Any> {
        return TransactionSynchronizationManager.forCurrentTransaction()
            .cast(org.springframework.transaction.reactive.TransactionSynchronizationManager::class.java)
            .flatMap { transactionSynchronizationManager ->
                // @Transactional(readOnly = true/false) 기반 라우팅
                val isReadOnly = transactionSynchronizationManager.isCurrentTransactionReadOnly()
                if (isReadOnly) {
                    Mono.just(SLAVE as Any)
                } else {
                    Mono.just(MASTER as Any)
                }
            }
            .onErrorResume {
                // 트랜잭션 컨텍스트 오류 시 기본값
                Mono.just(MASTER as Any)
            }
            .switchIfEmpty(
                // 트랜잭션이 없는 경우 Reactor Context 확인
                Mono.deferContextual { contextView ->
                    if (contextView.hasKey(DATASOURCE_TYPE_KEY)) {
                        Mono.just(contextView.get(DATASOURCE_TYPE_KEY) as Any)
                    } else {
                        Mono.just(MASTER as Any)
                    }
                }
            )
    }
}

object ReactiveContextUtils {
    const val DATASOURCE_TYPE_KEY = "DATASOURCE_TYPE"
    const val MASTER = "MASTER"
    const val SLAVE = "SLAVE"

    fun withMasterContext(): Context {
        return Context.of(DATASOURCE_TYPE_KEY, MASTER)
    }

    fun withSlaveContext(): Context {
        return Context.of(DATASOURCE_TYPE_KEY, SLAVE)
    }

    fun withReadOnlyContext(): Context {
        return withSlaveContext()
    }
}
