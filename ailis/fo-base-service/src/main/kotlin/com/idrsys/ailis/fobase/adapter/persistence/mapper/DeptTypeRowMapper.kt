package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.domain.model.DeptType
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoDeptType.CCO_DEPT_TYPE
import io.r2dbc.spi.Row

internal fun Row.toDeptType(): DeptType {
    return DeptType(
        deptTypeId = req(CCO_DEPT_TYPE.DEPT_TYPE_ID),
        deptCd = req(CCO_DEPT_TYPE.DEPT_CD),
        deptTypeCd = req(CCO_DEPT_TYPE.DEPT_TYPE_CD),
        useYn = req(CCO_DEPT_TYPE.USE_YN),
        creator = req(CCO_DEPT_TYPE.CREATOR),
        createDtime = req(CCO_DEPT_TYPE.CREATE_DTIME),
        updater = req(CCO_DEPT_TYPE.UPDATER),
        updateDtime = req(CCO_DEPT_TYPE.UPDATE_DTIME)
    )
}
