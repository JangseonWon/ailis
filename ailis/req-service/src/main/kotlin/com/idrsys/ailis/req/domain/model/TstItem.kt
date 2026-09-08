package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemUpdateCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_item")
class TstItem(
    tstItemId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    tstReqPathCd: String?,
    tstReqDivCd: String?,
    tstReqStatCd: String?,
    spcmCd: String?,
    emerYn: Boolean,
    retstNum: Int,
    tstStat1Cd: String,
    tstStat2Cd: String,
    tstRstTypeId: String,
    insurePrice: BigDecimal,
    stndPrice: BigDecimal,
    crcyCd: String,
    demandCharge: BigDecimal,
    supval: BigDecimal,
    addtax: BigDecimal,
    demandPriceUpdateYn: Boolean,
    demandPriceUpdateDtime: LocalDateTime?,
    closingCd: String?,
    closingDtime: LocalDateTime?,
    exrtId: Long?,
    closingDemandCharge: BigDecimal?,
    closingSupval: BigDecimal?,
    closingAddtax: BigDecimal?,
    chargeChangeCd: String?,
    closingMemo: String?,
    closingUser: String?,
    tstTatDt: LocalDate? = null,
    limsApplyCd: String = "LACD_DRAFT",
    limsApplyDtime: LocalDateTime? = null,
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

    @Column("tst_tat_dt")
    var tstTatDt: LocalDate? = tstTatDt
        private set

    @Column("lims_apply_cd")
    var limsApplyCd: String = limsApplyCd
        private set

    @Column("lims_apply_dtime")
    var limsApplyDtime: LocalDateTime? = limsApplyDtime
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

    fun update(command: TstItemUpdateCommand, updater: String) {
        this.tstReqPathCd = command.tstReqPathCd
        this.tstReqDivCd = command.tstReqDivCd
        this.tstReqStatCd = command.tstReqStatCd
        this.spcmCd = command.spcmCd
        this.emerYn = command.emerYn
        this.retstNum = command.retstNum
        this.tstStat1Cd = command.tstStat1Cd
        this.tstStat2Cd = command.tstStat2Cd
        this.tstRstTypeId = command.tstRstTypeId
        this.insurePrice = command.insurePrice
        this.stndPrice = command.stndPrice
        this.crcyCd = command.crcyCd
        this.demandCharge = command.demandCharge
        this.supval = command.supval
        this.addtax = command.addtax
        this.demandPriceUpdateYn = command.demandPriceUpdateYn
        this.demandPriceUpdateDtime = command.demandPriceUpdateDtime
        this.closingCd = command.closingCd
        this.closingDtime = command.closingDtime
        this.exrtId = command.exrtId
        this.closingDemandCharge = command.closingDemandCharge
        this.closingSupval = command.closingSupval
        this.closingAddtax = command.closingAddtax
        this.chargeChangeCd = command.chargeChangeCd
        this.closingMemo = command.closingMemo
        this.closingUser = command.closingUser
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun updateLimsApply(limsApplyCd: String, updater: String) {
        this.limsApplyCd = limsApplyCd
        this.limsApplyDtime = LocalDateTime.now()
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    /**
     * 검사항목 insert 시 BTS_STND_CHARGE 기준수가 정보 적용
     * @param stndPrice 기준가격
     * @param insurePrice 보험가격
     * @param crcyCd 통화코드
     * @param demandCharge 청구금액
     * @param supval 공급가액
     * @param addtax 부가세
     */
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

    /**
     * TAT 계산 결과 적용
     */
    internal fun applyTatDt(tatDt: LocalDate) {
        this.tstTatDt = tatDt
    }

    /**
     * 고객 수가 정보로 특정 필드 재정의 (stndPrice, insurePrice는 유지)
     * @param crcyCd 통화코드
     * @param demandCharge 청구금액
     * @param supval 공급가액
     * @param addtax 부가세
     */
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
}
