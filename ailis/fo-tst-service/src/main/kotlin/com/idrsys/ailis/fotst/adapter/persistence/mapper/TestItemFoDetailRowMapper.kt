package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestItemFoDetailInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal

internal fun Row.toTestItemFoDetailInfo(): TestItemFoDetailInfo = TestItemFoDetailInfo(
    tstCd = get("tst_cd", String::class.java)!!,
    tstNm = get("tst_nm", String::class.java)!!,
    tstMethodCd = get("tst_method_cd", String::class.java),
    tstDayweek = get("tst_dayweek", String::class.java),
    tstTatday = get("tst_tatday", Integer::class.java)?.toInt(),
    insuCd = get("insu_cd", String::class.java),
    insuCateNo = get("insu_cate_no", String::class.java),
    clncSgnf = get("clnc_sgnf", String::class.java),
    takeQnty = get("take_qnty", String::class.java),
    strgMethod = get("strg_method", String::class.java),
    spcmStbl = get("spcm_stbl", String::class.java),
    caution = get("caution", String::class.java),
    specimenInfo = get("specimen_info", String::class.java),
    stndPrice = get("stnd_price", BigDecimal::class.java),
    cntnFileId = get("cntn_file_id", String::class.java),
    cntnNm = get("cntn_nm", String::class.java)
)
