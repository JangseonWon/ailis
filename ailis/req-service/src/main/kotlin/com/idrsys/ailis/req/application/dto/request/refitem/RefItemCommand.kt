package com.idrsys.ailis.req.application.dto.request.refItem

data class RefItemUpdateCommand(
    val refCont: String
)

/**
 * LIMS → ex-gateway → req-service inner API 용 upsert command
 */
data class RefItemUpsertInnerCommand(
    val items: List<RefItemUpsertItem>,
    val updater: String
)

data class RefItemUpsertItem(
    val refCd: String,
    val refCont: String
)
