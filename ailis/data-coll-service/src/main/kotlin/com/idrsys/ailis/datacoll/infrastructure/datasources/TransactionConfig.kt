package com.idrsys.ailis.datacoll.infrastructure.datasources

import io.r2dbc.spi.ConnectionFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.r2dbc.connection.R2dbcTransactionManager
import org.springframework.transaction.reactive.TransactionalOperator

@Configuration
class TransactionConfig {

    /**
     * TransactionalOperator for SALES database
     *
     * Used by HospitalDataSyncJob for managing transactions
     */
    @Bean("SALES_TX_OPERATOR")
    fun salesTransactionalOperator(
        @Qualifier("SALES_CONN_FACTORY") salesConnectionFactory: ConnectionFactory
    ): TransactionalOperator {
        val transactionManager = R2dbcTransactionManager(salesConnectionFactory)
        return TransactionalOperator.create(transactionManager)
    }

    /**
     * TransactionalOperator for BASE database
     *
     * Available for other batch jobs if needed
     */
    @Bean("BASE_TX_OPERATOR")
    fun baseTransactionalOperator(
        @Qualifier("BASE_CONN_FACTORY") baseConnectionFactory: ConnectionFactory
    ): TransactionalOperator {
        val transactionManager = R2dbcTransactionManager(baseConnectionFactory)
        return TransactionalOperator.create(transactionManager)
    }
}
