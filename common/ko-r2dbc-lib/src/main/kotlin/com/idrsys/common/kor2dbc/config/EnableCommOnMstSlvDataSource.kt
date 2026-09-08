package com.idrsys.common.kor2dbc.config

import org.springframework.context.annotation.Import

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS)
@Import(R2dbcMasterSlaveDataSourceConfig::class)
annotation class EnableCommOnMstSlvDataSource
