package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.domain.model.Resource
import com.idrsys.ailis.base.generated.jooq.tables.CsyResource.CSY_RESOURCE
import io.r2dbc.spi.Row

internal fun Row.toResource(): Resource {
    return Resource(
        resourceId = opt(CSY_RESOURCE.RESOURCE_ID),
        resourceNm = req(CSY_RESOURCE.RESOURCE_NM),
        resourceTypeCd = req(CSY_RESOURCE.RESOURCE_TYPE_CD),
        path = req(CSY_RESOURCE.PATH),
        depth = req(CSY_RESOURCE.DEPTH),
        selector = opt(CSY_RESOURCE.SELECTOR),
        method = opt(CSY_RESOURCE.METHOD),
        authCd = req(CSY_RESOURCE.AUTH_CD),
        useYn = req(CSY_RESOURCE.USE_YN),
        creator = req(CSY_RESOURCE.CREATOR),
        createDtime = req(CSY_RESOURCE.CREATE_DTIME),
        updater = req(CSY_RESOURCE.UPDATER),
        updateDtime = req(CSY_RESOURCE.UPDATE_DTIME)
    )
}
