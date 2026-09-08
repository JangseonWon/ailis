package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.domain.model.Notification
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoNoti.CCO_NOTI
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoUser.CCO_USER
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoDept.CCO_DEPT
import io.r2dbc.spi.Row

internal fun Row.toNotification(): Notification = Notification(
    notiId = req(CCO_NOTI.NOTI_ID),
    notiTypeCd = req(CCO_NOTI.NOTI_TYPE_CD),
    notiTitle = req(CCO_NOTI.NOTI_TITLE),
    notiCont = req(CCO_NOTI.NOTI_CONT),
    putupYn = req(CCO_NOTI.PUTUP_YN),
    popNotiYn = req(CCO_NOTI.POP_NOTI_YN),
    topPutupStartDt = opt(CCO_NOTI.TOP_PUTUP_START_DT),
    topPutupEndDt = opt(CCO_NOTI.TOP_PUTUP_END_DT),
    readCnt = opt(CCO_NOTI.READ_CNT),
    rprsImgFileGrupId = opt(CCO_NOTI.RPRS_IMG_FILE_GRUP_ID),
    notiAtchFileGrupId = opt(CCO_NOTI.NOTI_ATCH_FILE_GRUP_ID),
    useYn = req(CCO_NOTI.USE_YN),
    creator = req(CCO_NOTI.CREATOR),
    createDtime = req(CCO_NOTI.CREATE_DTIME),
    updater = req(CCO_NOTI.UPDATER),
    updateDtime = req(CCO_NOTI.UPDATE_DTIME),
).also { notification ->
    notification.creatorNm = opt(CCO_USER.USER_NM)
    notification.deptNm = opt(CCO_DEPT.DEPT_NM)
}
