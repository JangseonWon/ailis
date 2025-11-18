package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.generated.jooq.tables.CcoDept.CCO_DEPT
import io.r2dbc.spi.Row

internal fun Row.toDepartment(): Department {
    return Department(
        deptCd = req(CCO_DEPT.DEPT_CD),
        upDeptCd = opt(CCO_DEPT.UP_DEPT_CD),
        deptNm = req(CCO_DEPT.DEPT_NM),
        deptAbbrNm = opt(CCO_DEPT.DEPT_ABBR_NM),
        deptEngNm = opt(CCO_DEPT.DEPT_ENG_NM),
        deptEngAbbrNm = opt(CCO_DEPT.DEPT_ENG_ABBR_NM),
        deptLvl = req(CCO_DEPT.DEPT_LVL),
        sortOrder = req(CCO_DEPT.SORT_ORDER),
        deptheadId = opt(CCO_DEPT.DEPTHEAD_ID),
        deptTypeCd = req(CCO_DEPT.DEPT_TYPE_CD),
        locDivCd = opt(CCO_DEPT.LOC_DIV_CD),
        deptOpenDt = opt(CCO_DEPT.DEPT_OPEN_DT),
        deptCloseDt = opt(CCO_DEPT.DEPT_CLOSE_DT),
        telNo = opt(CCO_DEPT.TEL_NO),
        faxNo = opt(CCO_DEPT.FAX_NO),
        zipcd = opt(CCO_DEPT.ZIPCD),
        addr1 = opt(CCO_DEPT.ADDR1),
        addr2 = opt(CCO_DEPT.ADDR2),
        bzoffiCd = opt(CCO_DEPT.BZOFFI_CD),
        useYn = req(CCO_DEPT.USE_YN),
        creator = req(CCO_DEPT.CREATOR),
        createDtime = req(CCO_DEPT.CREATE_DTIME),
        updater = req(CCO_DEPT.UPDATER),
        updateDtime = req(CCO_DEPT.UPDATE_DTIME)
    )
}
