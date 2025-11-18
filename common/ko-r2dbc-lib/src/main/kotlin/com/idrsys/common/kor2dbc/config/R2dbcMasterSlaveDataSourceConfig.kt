package com.idrsys.common.kor2dbc.config

import com.idrsys.common.kor2dbc.datasource.CustomDatabaseProperties
import com.idrsys.common.kor2dbc.datasource.DatabaseProperties
import com.idrsys.common.kor2dbc.datasource.R2dbcConnectionProperties
import com.idrsys.common.kor2dbc.datasource.ReadWriteRoutingConnectionFactory
import io.r2dbc.pool.ConnectionPool
import io.r2dbc.pool.ConnectionPoolConfiguration
import io.r2dbc.spi.ConnectionFactories
import io.r2dbc.spi.ConnectionFactory
import io.r2dbc.spi.ConnectionFactoryOptions
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.core.convert.converter.Converter
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.r2dbc.connection.R2dbcTransactionManager
import org.springframework.transaction.ReactiveTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement

@Configuration
@EnableTransactionManagement
class R2dbcMasterSlaveDataSourceConfig(
    private val databaseProperties: DatabaseProperties,
    private val customDatabaseProperties: CustomDatabaseProperties,
    private val converters: List<Converter<*, *>>
) : AbstractR2dbcConfiguration() {

    private fun getConnectionFactory(dsProperty: R2dbcConnectionProperties): ConnectionFactory =
        ConnectionFactoryOptions.builder()
            .from(ConnectionFactoryOptions.parse(dsProperty.url))
            .option(ConnectionFactoryOptions.USER, dsProperty.username)
            .option(ConnectionFactoryOptions.PASSWORD, dsProperty.password)
            .build()
            .run {
                val configuration = ConnectionPoolConfiguration.builder(ConnectionFactories.get(this))
                    .initialSize(dsProperty.pool.initialSize)
                    .maxSize(dsProperty.pool.maxSize)
                    .maxIdleTime(dsProperty.pool.maxIdleTime)
                    .validationQuery(dsProperty.pool.validationQuery)
                    .build()

                ConnectionPool(configuration)
            }

    @Bean("masterConnectionFactory")
    fun masterConnectionFactory(): ConnectionFactory = getConnectionFactory(databaseProperties.master)

    @Bean("slaveConnectionFactory")
    fun slaveConnectionFactory(): ConnectionFactory? =
        if (customDatabaseProperties.readOnlyRouting && customDatabaseProperties.slave.enabled) {
            databaseProperties.slave?.run {
                getConnectionFactory(this)
            }
        } else null

    @Bean
    @Primary
    override fun connectionFactory(): ConnectionFactory {
        return if (customDatabaseProperties.readOnlyRouting && customDatabaseProperties.slave.enabled && databaseProperties.slave != null) {
            val routingConnectionFactory = ReadWriteRoutingConnectionFactory()
            routingConnectionFactory.setTargetConnectionFactories(
                mapOf<String, ConnectionFactory>(
                    ReadWriteRoutingConnectionFactory.MASTER to masterConnectionFactory(),
                    ReadWriteRoutingConnectionFactory.SLAVE to slaveConnectionFactory()!!
                )
            )
            routingConnectionFactory.setDefaultTargetConnectionFactory(masterConnectionFactory())
            routingConnectionFactory
        } else {
            masterConnectionFactory()
        }
    }

    @Bean
    @Primary
    fun r2dbcEntityTemplate(): R2dbcEntityTemplate {
        return R2dbcEntityTemplate(connectionFactory())
    }

    @Bean
    fun reactiveTransactionManager(): ReactiveTransactionManager {
        return R2dbcTransactionManager(connectionFactory())
    }

    override fun getCustomConverters(): MutableList<Any> = converters.toMutableList()
}
