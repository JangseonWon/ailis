package com.idrsys.ailis.base.adapter.persistence.mapper


import com.idrsys.ailis.base.domain.model.ApprovalLine
import com.idrsys.ailis.base.generated.jooq.tables.CcoApprLine.CCO_APPR_LINE
import io.r2dbc.spi.Row

internal fun Row.toApprovalLine(): ApprovalLine {
    return ApprovalLine(
        apprLineId = req(CCO_APPR_LINE.APPR_LINE_ID),
        apprDocTypeCd = req(CCO_APPR_LINE.APPR_DOC_TYPE_CD),
        apprSeq = req(CCO_APPR_LINE.APPR_SEQ),
        apprPersonEmpNo = req(CCO_APPR_LINE.APPR_PERSON_EMP_NO),
        creator = req(CCO_APPR_LINE.CREATOR),
        createDtime = req(CCO_APPR_LINE.CREATE_DTIME),
        updater = req(CCO_APPR_LINE.UPDATER),
        updateDtime = req(CCO_APPR_LINE.UPDATE_DTIME)
    )
}