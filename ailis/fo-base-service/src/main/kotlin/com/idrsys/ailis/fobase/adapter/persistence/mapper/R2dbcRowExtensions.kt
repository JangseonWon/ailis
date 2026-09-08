package com.idrsys.ailis.fobase.adapter.persistence.mapper

import io.r2dbc.spi.Row
import org.jooq.Field

internal fun <T : Any> Row.req(field: Field<T>): T =
    get(field.name, field.dataType.type)
        ?: error("Column ${field.name} was null (required)")

internal fun <T : Any> Row.opt(field: Field<T>): T? =
    get(field.name, field.dataType.type)