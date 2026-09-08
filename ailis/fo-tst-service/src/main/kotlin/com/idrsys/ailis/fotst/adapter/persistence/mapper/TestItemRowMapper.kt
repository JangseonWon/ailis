package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.domain.model.StandardCharge
import com.idrsys.ailis.fotst.domain.model.TestItem
import com.idrsys.ailis.fotst.domain.model.TestItemSpecimen
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toTestItem(): TestItem {
    return TestItem(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstLargeCateCd = this.get("tst_large_cate_cd", String::class.java)!!,
        tstMediumCateCd = this.get("tst_medium_cate_cd", String::class.java)!!,
        startDt = this.get("start_dt", LocalDate::class.java)!!,
        endDt = this.get("end_dt", LocalDate::class.java)!!,
        useYn = this.get("use_yn", Boolean::class.java)!!,
        reqPossYn = this.get("req_poss_yn", Boolean::class.java)!!,
        webKorYn = this.get("web_kor_yn", Boolean::class.java)!!,
        webEngYn = this.get("web_eng_yn", Boolean::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        tstAbbrNm = this.get("tst_abbr_nm", String::class.java)!!,
        tstEngNm = this.get("tst_eng_nm", String::class.java)!!,
        tstEngAbbrNm = this.get("tst_eng_abbr_nm", String::class.java)!!,
        tstIntNm = this.get("tst_int_nm", String::class.java),
        rstTypeShortYn = this.get("rst_type_short_yn", Boolean::class.java)!!,
        rstTypeLongYn = this.get("rst_type_long_yn", Boolean::class.java)!!,
        rstTypeFileYn = this.get("rst_type_file_yn", Boolean::class.java)!!,
        rstTypeUrlYn = this.get("rst_type_url_yn", Boolean::class.java)!!,
        diseaseCd = this.get("disease_cd", String::class.java),
        tstMethodCd = this.get("tst_method_cd", String::class.java),
        refVal = this.get("ref_val", String::class.java),
        engRefVal = this.get("eng_ref_val", String::class.java),
        clncSgnf = this.get("clnc_sgnf", String::class.java),
        engClncSgnf = this.get("eng_clnc_sgnf", String::class.java),
        tstDesc = this.get("tst_desc", String::class.java),
        tstEngDesc = this.get("tst_eng_desc", String::class.java),
        tstDayweek = this.get("tst_dayweek", String::class.java),
        tstTatday = this.get("tst_tatday", Integer::class.java)?.toInt(),
        insuApplyCd = this.get("insu_apply_cd", String::class.java),
        insuCd = this.get("insu_cd", String::class.java),
        insuCateNo = this.get("insu_cate_no", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}

internal fun Row.toStandardCharge(): StandardCharge {
    return StandardCharge(
        stndChargeId = this.get("stnd_charge_id", String::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        applyStartDt = this.get("apply_start_dt", LocalDate::class.java)!!,
        applyEndDt = this.get("apply_end_dt", LocalDate::class.java)!!,
        insuCd = this.get("insu_cd", String::class.java),
        insuCateNo = this.get("insu_cate_no", String::class.java),
        relatValuePoint = this.get("relat_value_point", BigDecimal::class.java),
        insurePrice = this.get("insure_price", BigDecimal::class.java)!!,
        qladCharge = this.get("qlad_charge", BigDecimal::class.java)!!,
        stndPrice = this.get("stnd_price", BigDecimal::class.java)!!,
        lowestCharge = this.get("lowest_charge", BigDecimal::class.java)!!,
        qladCd = this.get("qlad_cd", String::class.java),
        relatValueQladPoint = this.get("relat_value_qlad_point", BigDecimal::class.java)!!,
        outputInsuCd = this.get("output_insu_cd", String::class.java),
        totalQladCharge = this.get("total_qlad_charge", BigDecimal::class.java)!!,
        supval = this.get("supval", BigDecimal::class.java)!!,
        addtax = this.get("addtax", BigDecimal::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!
    )
}

internal fun Row.toTestItemSpecimen(): TestItemSpecimen {
    return TestItemSpecimen(
        spcmId = this.get("spcm_id", String::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        spcmCd = this.get("spcm_cd", String::class.java)!!,
        sortOrder = this.get("sort_order", Integer::class.java)!!.toInt(),
        estlYn = this.get("estl_yn", Boolean::class.java)!!,
        takeQnty = this.get("take_qnty", String::class.java)!!,
        engTakeQnty = this.get("eng_take_qnty", String::class.java)!!,
        useQnty = this.get("use_qnty", String::class.java)!!,
        engUseQnty = this.get("eng_use_qnty", String::class.java)!!,
        strgMethod = this.get("strg_method", String::class.java)!!,
        engStrgMethod = this.get("eng_strg_method", String::class.java)!!,
        spcmStbl = this.get("spcm_stbl", String::class.java),
        engSpcmStbl = this.get("eng_spcm_stbl", String::class.java),
        takeMethod = this.get("take_method", String::class.java),
        engTakeMethod = this.get("eng_take_method", String::class.java),
        spcmDesc = this.get("spcm_desc", String::class.java)!!,
        engDesc = this.get("eng_desc", String::class.java),
        caution = this.get("caution", String::class.java)!!,
        engCaution = this.get("eng_caution", String::class.java)!!,
        spcmCntnCd = this.get("spcm_cntn_cd", String::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java),
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)
    )
}
