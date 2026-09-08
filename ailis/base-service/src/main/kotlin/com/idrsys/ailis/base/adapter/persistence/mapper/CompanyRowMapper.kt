
package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.domain.model.Company
import com.idrsys.ailis.base.generated.jooq.tables.CcoCompany.CCO_COMPANY
import io.r2dbc.spi.Row

internal fun Row.toCompany(): Company {
    return Company(
        compCd = req(CCO_COMPANY.COMP_CD),
        compNm = req(CCO_COMPANY.COMP_NM),
        engCompNm = opt(CCO_COMPANY.ENG_COMP_NM),
        rprsNm = opt(CCO_COMPANY.RPRS_NM),
        compDivCd = opt(CCO_COMPANY.COMP_DIV_CD),
        compTypeCd = opt(CCO_COMPANY.COMP_TYPE_CD),
        bzseNm = opt(CCO_COMPANY.BZSE_NM),
        bztpNm = opt(CCO_COMPANY.BZTP_NM),
        telNo = opt(CCO_COMPANY.TEL_NO),
        faxNo = opt(CCO_COMPANY.FAX_NO),
        zipcd = opt(CCO_COMPANY.ZIPCD),
        addr1 = opt(CCO_COMPANY.ADDR1),
        addr2 = opt(CCO_COMPANY.ADDR2),
        engAddr1 = opt(CCO_COMPANY.ENG_ADDR1),
        engAddr2 = opt(CCO_COMPANY.ENG_ADDR2),
        bizrno = opt(CCO_COMPANY.BIZRNO),
        compLogoImgPath = opt(CCO_COMPANY.COMP_LOGO_IMG_PATH),
        hpUrl = opt(CCO_COMPANY.HP_URL),
        useYn = req(CCO_COMPANY.USE_YN),
        creator = req(CCO_COMPANY.CREATOR),
        createDtime = req(CCO_COMPANY.CREATE_DTIME),
        updater = req(CCO_COMPANY.UPDATER),
        updateDtime = req(CCO_COMPANY.UPDATE_DTIME)
    )
}
