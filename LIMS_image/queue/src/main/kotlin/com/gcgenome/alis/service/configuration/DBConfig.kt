package com.gcgenome.alis.service.configuration

import io.r2dbc.spi.ConnectionFactories
import io.r2dbc.spi.ConnectionFactory
import io.r2dbc.spi.ConnectionFactoryOptions
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.transaction.support.TransactionTemplate
import javax.sql.DataSource

@Configuration
class DBConfig {

    @Bean
    fun alisDataSource() : DataSource{
        val dataSourceBuilder = DataSourceBuilder.create()
        dataSourceBuilder.driverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
        dataSourceBuilder.url("jdbc:sqlserver://172.19.208.202:14032;database=LC32_GCGENOME")
        dataSourceBuilder.username("interface32")
        dataSourceBuilder.password("gcpmc9347!\$*")
        return dataSourceBuilder.build()
    }

    @Bean
    fun limsFactory() : ConnectionFactory{
        val options = ConnectionFactoryOptions.builder()
            .option(ConnectionFactoryOptions.HOST, "gemini")
            .option(ConnectionFactoryOptions.PORT, 5432)
            .option(ConnectionFactoryOptions.DATABASE, "lims")
            .option(ConnectionFactoryOptions.USER, "alis_sender")
            .option(ConnectionFactoryOptions.PASSWORD, "alis_sender1004")
            .option(ConnectionFactoryOptions.DRIVER, "postgresql")
            .build()
        return ConnectionFactories.get(options)
    }

    @Bean
    fun limsDatabaseClient(@Qualifier("limsFactory") limsConnectionFactory: ConnectionFactory) =
        DatabaseClient.create(limsConnectionFactory)

    @Bean
    fun alisTransactionTemplate(dataSource : DataSource) : TransactionTemplate{
        val transactionManager = DataSourceTransactionManager(dataSource)
        return TransactionTemplate(transactionManager)
    }
}
