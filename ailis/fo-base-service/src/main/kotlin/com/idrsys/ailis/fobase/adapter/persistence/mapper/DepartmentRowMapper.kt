package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.application.dto.query.DepartmentQuery
import com.idrsys.ailis.fobase.domain.model.Department
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoDept.CCO_DEPT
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
        barcodeStartNo = opt(CCO_DEPT.BARCODE_START_NO),
        barcodeEndNo = opt(CCO_DEPT.BARCODE_END_NO),
        creator = req(CCO_DEPT.CREATOR),
        createDtime = req(CCO_DEPT.CREATE_DTIME),
        updater = req(CCO_DEPT.UPDATER),
        updateDtime = req(CCO_DEPT.UPDATE_DTIME),
        branchBcd = opt(CCO_DEPT.BRANCH_BCD),
    )
}

/**
 dept 데이터 정합성 문제로 user에서 사용하는 dept에는 아래 값이 null 일 경우 return
 */
internal fun Row.toDepartmentOrNull(): Department? {
    val deptCd = opt(CCO_DEPT.DEPT_CD)
    val deptNm = opt(CCO_DEPT.DEPT_NM)

    if (deptCd == null || deptNm == null) {
        return null
    }

    return Department(
        deptCd = deptCd,
        upDeptCd = opt(CCO_DEPT.UP_DEPT_CD),
        deptNm = deptNm,
        deptAbbrNm = opt(CCO_DEPT.DEPT_ABBR_NM),
        deptEngNm = opt(CCO_DEPT.DEPT_ENG_NM),
        deptEngAbbrNm = opt(CCO_DEPT.DEPT_ENG_ABBR_NM),
        deptLvl = req(CCO_DEPT.DEPT_LVL),
        sortOrder = req(CCO_DEPT.SORT_ORDER),
        deptheadId = opt(CCO_DEPT.DEPTHEAD_ID),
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
        barcodeStartNo = opt(CCO_DEPT.BARCODE_START_NO),
        barcodeEndNo = opt(CCO_DEPT.BARCODE_END_NO),
        creator = req(CCO_DEPT.CREATOR),
        createDtime = req(CCO_DEPT.CREATE_DTIME),
        updater = req(CCO_DEPT.UPDATER),
        updateDtime = req(CCO_DEPT.UPDATE_DTIME),
        branchBcd = opt(CCO_DEPT.BRANCH_BCD),
    )
}

/**
 * Department 도메인 모델을 DepartmentWithDeptTypes Query DTO로 변환
 */
internal fun Department.toDepartmentWithDeptTypes(deptTypeCodes: List<String>): DepartmentQuery {
    return DepartmentQuery(
        deptCd = this.deptCd,
        upDeptCd = this.upDeptCd,
        deptNm = this.deptNm,
        deptAbbrNm = this.deptAbbrNm,
        deptEngNm = this.deptEngNm,
        deptEngAbbrNm = this.deptEngAbbrNm,
        deptLvl = this.deptLvl,
        sortOrder = this.sortOrder,
        deptheadId = this.deptheadId,
        deptTypes = deptTypeCodes,
        locDivCd = this.locDivCd,
        deptOpenDt = this.deptOpenDt,
        deptCloseDt = this.deptCloseDt,
        telNo = this.telNo,
        faxNo = this.faxNo,
        zipcd = this.zipcd,
        addr1 = this.addr1,
        addr2 = this.addr2,
        bzoffiCd = this.bzoffiCd,
        useYn = this.useYn,
        barcodeStartNo = this.barcodeStartNo,
        barcodeEndNo = this.barcodeEndNo,
        branchBcd = this.branchBcd,
        creator = this.creator,
        createDtime = this.createDtime,
        updater = this.updater,
        updateDtime = this.updateDtime
    )
}
