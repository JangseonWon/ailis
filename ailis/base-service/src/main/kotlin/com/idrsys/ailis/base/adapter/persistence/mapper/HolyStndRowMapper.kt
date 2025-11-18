package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.domain.model.HolyStnd
import com.idrsys.ailis.base.generated.jooq.tables.CsyHolyStnd.CSY_HOLY_STND
import io.r2dbc.spi.Row

internal fun Row.toHolyStnd(): HolyStnd {
    return HolyStnd(
        holyId = req(CSY_HOLY_STND.HOLY_ID),
        holyNm = req(CSY_HOLY_STND.HOLY_NM),
        holyDt = req(CSY_HOLY_STND.HOLY_DT),
        solarYn = opt(CSY_HOLY_STND.SOLAR_YN),
        useYn = req(CSY_HOLY_STND.USE_YN),
        creator = req(CSY_HOLY_STND.CREATOR),
        createDtime = req(CSY_HOLY_STND.CREATE_DTIME),
        updater = req(CSY_HOLY_STND.UPDATER),
        updateDtime = req(CSY_HOLY_STND.UPDATE_DTIME)
    )
}