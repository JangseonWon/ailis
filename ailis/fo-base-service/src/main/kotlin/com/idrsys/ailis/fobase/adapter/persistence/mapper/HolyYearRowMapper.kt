package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.domain.model.HolyYear
import com.idrsys.ailis.fobase.generated.jooq.tables.CsyHolyYear.CSY_HOLY_YEAR
import io.r2dbc.spi.Row

internal fun Row.toHolyYear(): HolyYear {
    return HolyYear(
        holyId = req(CSY_HOLY_YEAR.HOLY_ID),
        holyNm = req(CSY_HOLY_YEAR.HOLY_NM),
        holyDt = req(CSY_HOLY_YEAR.HOLY_DT),
        applyYear = req(CSY_HOLY_YEAR.APPLY_YEAR),
        useYn = req(CSY_HOLY_YEAR.USE_YN),
        creator = req(CSY_HOLY_YEAR.CREATOR),
        createDtime = req(CSY_HOLY_YEAR.CREATE_DTIME),
        updater = req(CSY_HOLY_YEAR.UPDATER),
        updateDtime = req(CSY_HOLY_YEAR.UPDATE_DTIME)
    )
}
