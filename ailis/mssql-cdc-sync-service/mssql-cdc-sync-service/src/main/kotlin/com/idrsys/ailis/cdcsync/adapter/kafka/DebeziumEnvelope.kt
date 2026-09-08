package com.idrsys.ailis.cdcsync.adapter.kafka

data class DebeziumEnvelope(
    val payload: DebeziumPayload
)

data class DebeziumPayload(
    val before: Map<String, Any?>? = null,
    val after: Map<String, Any?>? = null,
    val source: DebeziumSource,
    val op: String  // r=snapshot, c=insert, u=update, d=delete
)

data class DebeziumSource(
    val db: String,
    val schema: String,
    val table: String
)
