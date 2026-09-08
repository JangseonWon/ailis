package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_item")
class RbsTstItem(
    tstItemId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    tstReqPathCd: String?,
    tstReqDivCd: String?,
    tstReqStatCd: String?,
    spcmCd: String?,
    emerYn: Boolean = false,
    retstNum: Int = 0,
    tstStat1Cd: String = "TSTS_W",
    tstStat2Cd: String = "TSTS_W",
    tstRstTypeId: String = "NONE",
    insurePrice: BigDecimal = BigDecimal.ZERO,
    stndPrice: BigDecimal = BigDecimal.ZERO,
    crcyCd: String = "CRCY_KRW",
    demandCharge: BigDecimal = BigDecimal.ZERO,
    supval: BigDecimal = BigDecimal.ZERO,
    addtax: BigDecimal = BigDecimal.ZERO,
    demandPriceUpdateYn: Boolean = false,
    demandPriceUpdateDtime: LocalDateTime? = null,
    closingCd: String? = "CLCD_N",
    closingDtime: LocalDateTime? = null,
    exrtId: Long? = null,
    closingDemandCharge: BigDecimal? = null,
    closingSupval: BigDecimal? = null,
    closingAddtax: BigDecimal? = null,
    chargeChangeCd: String? = null,
    closingMemo: String? = null,
    closingUser: String? = null,
    awbCom: String? = null,
    awbNo: String? = null,
    tstTatDt: LocalDate? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "tstItemId")
    @Column("tst_item_id")
    val tstItemId: String? = tstItemId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("tst_req_path_cd")
    var tstReqPathCd: String? = tstReqPathCd
        private set

    @Column("tst_req_div_cd")
    var tstReqDivCd: String? = tstReqDivCd
        private set

    @Column("tst_req_stat_cd")
    var tstReqStatCd: String? = tstReqStatCd
        private set

    @Column("spcm_cd")
    var spcmCd: String? = spcmCd
        private set

    @Column("emer_yn")
    var emerYn: Boolean = emerYn
        private set

    @Column("retst_num")
    var retstNum: Int = retstNum
        private set

    @Column("tst_stat1_cd")
    var tstStat1Cd: String = tstStat1Cd
        private set

    @Column("tst_stat2_cd")
    var tstStat2Cd: String = tstStat2Cd
        private set

    @Column("tst_rst_type_id")
    var tstRstTypeId: String = tstRstTypeId
        private set

    @Column("insure_price")
    var insurePrice: BigDecimal = insurePrice
        private set

    @Column("stnd_price")
    var stndPrice: BigDecimal = stndPrice
        private set

    @Column("crcy_cd")
    var crcyCd: String = crcyCd
        private set

    @Column("demand_charge")
    var demandCharge: BigDecimal = demandCharge
        private set

    @Column("supval")
    var supval: BigDecimal = supval
        private set

    @Column("addtax")
    var addtax: BigDecimal = addtax
        private set

    @Column("demand_price_update_yn")
    var demandPriceUpdateYn: Boolean = demandPriceUpdateYn
        private set

    @Column("demand_price_update_dtime")
    var demandPriceUpdateDtime: LocalDateTime? = demandPriceUpdateDtime
        private set

    @Column("closing_cd")
    var closingCd: String? = closingCd
        private set

    @Column("closing_dtime")
    var closingDtime: LocalDateTime? = closingDtime
        private set

    @Column("exrt_id")
    var exrtId: Long? = exrtId
        private set

    @Column("closing_demand_charge")
    var closingDemandCharge: BigDecimal? = closingDemandCharge
        private set

    @Column("closing_supval")
    var closingSupval: BigDecimal? = closingSupval
        private set

    @Column("closing_addtax")
    var closingAddtax: BigDecimal? = closingAddtax
        private set

    @Column("charge_change_cd")
    var chargeChangeCd: String? = chargeChangeCd
        private set

    @Column("closing_memo")
    var closingMemo: String? = closingMemo
        private set

    @Column("closing_user")
    var closingUser: String? = closingUser
        private set

    @Column("awb_com")
    var awbCom: String? = awbCom
        private set

    @Column("awb_no")
    var awbNo: String? = awbNo
        private set

    @Column("tst_tat_dt")
    var tstTatDt: LocalDate? = tstTatDt
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

    internal fun applyTatDt(tatDt: LocalDate) {
        this.tstTatDt = tatDt
    }

    internal fun applyCharges(
        stndPrice: BigDecimal,
        insurePrice: BigDecimal,
        crcyCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal
    ) {
        this.stndPrice = stndPrice
        this.insurePrice = insurePrice
        this.crcyCd = crcyCd
        this.demandCharge = demandCharge
        this.supval = supval
        this.addtax = addtax
    }

    internal fun applyCustomerChargeOverride(
        crcyCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal
    ) {
        this.crcyCd = crcyCd
        this.demandCharge = demandCharge
        this.supval = supval
        this.addtax = addtax
    }

    internal fun applyConfirm(
        tstReqStatCd: String,
        awbCom: String?,
        awbNo: String?,
        updater: String,
        updateDtime: LocalDateTime,
    ) {
        this.tstReqStatCd = tstReqStatCd
        this.awbCom = awbCom
        this.awbNo = awbNo
        this.updater = updater
        this.updateDtime = updateDtime
    }
}

/**
 * 의뢰(patient) 확정 판단 규칙: 항목이 1건 이상이고 전부 확정(RQST_S)일 때만 true.
 * (확정/수정 재평가/삭제 재평가에서 공통 사용)
 */
fun List<RbsTstItem>.isAllConfirmed(): Boolean =
    isNotEmpty() && all { it.tstReqStatCd == "RQST_S" }
