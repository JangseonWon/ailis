package com.idrsys.event.vo

data class DomainEvent(
    val entityType: String = "",
    val routingKey: String,
    val bodyPkey: String? = null,
    val body: String,
    val version: String,
    val timestamp: Long? = null,
    val dataType: EventDataType = EventDataType.JSON
)

enum class DomainEventStatus(val status: String) {
    RECEIVED("RECEIVED"),
    DONE("DONE"),
    SKIP("SKIP"),
    FAIL("FAIL")
}

enum class EventDataType {
    JSON,
    XML
}
