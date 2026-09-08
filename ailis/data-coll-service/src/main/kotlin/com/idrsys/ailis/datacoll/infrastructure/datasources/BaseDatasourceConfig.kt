package com.idrsys.ailis.datacoll.infrastructure.datasources

import com.idrsys.ailis.datacoll.infrastructure.config.AppConfig
import io.r2dbc.pool.ConnectionPool
import io.r2dbc.pool.ConnectionPoolConfiguration
import io.r2dbc.spi.ConnectionFactories
import io.r2dbc.spi.ConnectionFactory
import io.r2dbc.spi.ConnectionFactoryOptions
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.core.R2dbcEntityOperations
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.r2dbc.dialect.PostgresDialect
import org.springframework.r2dbc.core.DatabaseClient
import java.time.Duration

@Configuration
class BaseDatasourceConfig(val datasourceList: AppConfig.DatasourceList) {

    private fun getConnectionFactory(dsProperty: AppConfig.DatasourceProperty): ConnectionFactory =
        ConnectionFactoryOptions.builder()
            .from(ConnectionFactoryOptions.parse(dsProperty.url))
            .option(ConnectionFactoryOptions.USER, dsProperty.username)
            .option(ConnectionFactoryOptions.PASSWORD, dsProperty.password)
            .build()
            .run {
                val configuration = ConnectionPoolConfiguration.builder(ConnectionFactories.get(this))
                    .maxLifeTime(Duration.ofSeconds(1800))
                    .maxIdleTime(Duration.ofSeconds(1800))
                    .initialSize(3)
                    .maxSize(10)
                    .validationQuery("SELECT 1")
                    .build();

                ConnectionPool(configuration)
            }

    @Bean("BASE_CONN_FACTORY")
    fun masterPartnerConnectionFactory(): ConnectionFactory {
        return datasourceList.databases
            ?.get("base")
            ?.get("master")
            ?.let {
                getConnectionFactory(it)
            } ?: throw IllegalStateException("Base Master DB 접속정보가 설정되지 않았습니다.")
    }

    @Bean("BASE_DB_CLIENT")
    fun baseDatabaseClient(@Qualifier("BASE_CONN_FACTORY") connectionFactory: ConnectionFactory): DatabaseClient {
        return DatabaseClient.create(connectionFactory)
    }

    @Bean
    fun baseR2dbcEntityOperations(@Qualifier("BASE_DB_CLIENT") baseDatabaseClient: DatabaseClient): R2dbcEntityOperations {
        return R2dbcEntityTemplate(baseDatabaseClient, PostgresDialect.INSTANCE)
    }
}
