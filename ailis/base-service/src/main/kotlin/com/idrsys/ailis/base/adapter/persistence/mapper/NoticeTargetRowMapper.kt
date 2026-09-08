package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.domain.model.NoticeTarget
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_NOTI_TARGET
import io.r2dbc.spi.Row

internal fun Row.toNoticeTarget(): NoticeTarget = NoticeTarget(
    notiTargetId = req(CCO_NOTI_TARGET.NOTI_TARGET_ID),
    notiId       = req(CCO_NOTI_TARGET.NOTI_ID),
    notiTargetCd = req(CCO_NOTI_TARGET.NOTI_TARGET_CD),
    creator      = req(CCO_NOTI_TARGET.CREATOR),
    createDtime  = req(CCO_NOTI_TARGET.CREATE_DTIME),
    updater      = req(CCO_NOTI_TARGET.UPDATER),
    updateDtime  = req(CCO_NOTI_TARGET.UPDATE_DTIME)
)
