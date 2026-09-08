package com.idrsys.ailis.req.application.required.repository.labsTstAttrCd

import com.idrsys.ailis.req.application.required.external.LabsCodeListItem

interface LabsTstAttrCdRepository {
    suspend fun deleteAll(): Int
    suspend fun insertAll(items: List<LabsCodeListItem>): Int
}
