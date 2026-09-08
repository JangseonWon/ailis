package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.domain.enums.UserStatEnum
import com.idrsys.ailis.fobase.domain.model.User
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoUser.CCO_USER
import io.r2dbc.spi.Row

internal fun Row.toUser(): User = User(
    userId = req(CCO_USER.USER_ID),
    userNm = req(CCO_USER.USER_NM),
    deptCd = opt(CCO_USER.DEPT_CD),
    empNo = opt(CCO_USER.EMP_NO),
    langTypeCd = opt(CCO_USER.LANG_TYPE_CD),
    natnCd = opt(CCO_USER.NATN_CD),
    userEngNm = opt(CCO_USER.USER_ENG_NM),
    ofpoCd = opt(CCO_USER.OFPO_CD),
    jbpoCd = opt(CCO_USER.JBPO_CD),
    emailAddr = opt(CCO_USER.EMAIL_ADDR),
    bzMoblPhno = opt(CCO_USER.BZ_MOBL_PHNO),
    moblPhno = opt(CCO_USER.MOBL_PHNO),
    offcTelNo = opt(CCO_USER.OFFC_TEL_NO),
    offcExtnTelNo = opt(CCO_USER.OFFC_EXTN_TEL_NO),
    emplDivCd = req(CCO_USER.EMPL_DIV_CD),
    userStat = UserStatEnum.valueOf(req(CCO_USER.USER_STAT)),
    pswd = opt(CCO_USER.PSWD),
    pswdChngDtime = opt(CCO_USER.PSWD_CHNG_DTIME),
    pswdIntlYn = req(CCO_USER.PSWD_INTL_YN),
    loginFailNum = req(CCO_USER.LOGIN_FAIL_NUM),
    lastLoginDtime = opt(CCO_USER.LAST_LOGIN_DTIME),
    ecnyDt = req(CCO_USER.ECNY_DT),
    lcnyDt = opt(CCO_USER.LCNY_DT),
    basicRoleCd = req(CCO_USER.BASIC_ROLE_CD),
    addRoleLst = opt(CCO_USER.ADD_ROLE_LST),
    remark = opt(CCO_USER.REMARK),
    loginPossYn = req(CCO_USER.LOGIN_POSS_YN),
    useYn = req(CCO_USER.USE_YN),
    creator = req(CCO_USER.CREATOR),
    createDtime = req(CCO_USER.CREATE_DTIME),
    updater = req(CCO_USER.UPDATER),
    updateDtime = req(CCO_USER.UPDATE_DTIME)
)