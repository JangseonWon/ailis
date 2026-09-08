package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import io.r2dbc.spi.Row

internal fun Row.toTestItemSimpleInfo(tstNmColumnName: String): TestItemSimpleInfo {
    return TestItemSimpleInfo(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get(tstNmColumnName, String::class.java)!!,
        insuCd = this.get("insu_cd", String::class.java),
        tstDayweek = this.get("tst_dayweek", String::class.java),
        tstTatday = this.get("tst_tatday", Integer::class.java)?.toInt(),
        isOpenGenome = this.get("is_open_genome", Boolean::class.java) ?: false,
        isOpenLabs = this.get("is_open_labs", Boolean::class.java) ?: false
    )
}
