package com.idrsys.common.kor2dbc.datasource

import java.time.Duration

data class DatabaseProperties(
    var master: R2dbcConnectionProperties = R2dbcConnectionProperties(),
    var slave: R2dbcConnectionProperties? = R2dbcConnectionProperties()
)

data class R2dbcConnectionProperties(
    var url: String = "",
    var username: String = "",
    var password: String = "",
    var pool: PoolProperties = PoolProperties()
)

data class PoolProperties(
    var initialSize: Int = 5,
    var maxSize: Int = 20,
    var maxIdleTime: Duration = Duration.ofMinutes(30),
    var validationQuery: String = "SELECT 1"
)

data class CustomDatabaseProperties(
    var master: DatabaseConfig = DatabaseConfig(),
    var slave: DatabaseConfig = DatabaseConfig(),
    var readOnlyRouting: Boolean = true
)

data class DatabaseConfig(
    var enabled: Boolean = true
)
