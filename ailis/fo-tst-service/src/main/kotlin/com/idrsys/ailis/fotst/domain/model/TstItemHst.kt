package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_item_hst")
class TstItemHst(
    tstItemHstId: String? = null,
    hstCd: String,
    hstMemo: String? = null,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyCd: String,
    limsApplyDtime: LocalDateTime?,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    tstReqPathCd: String?,
    tstReqDivCd: String?,
    tstReqStatCd: String,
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
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "tstItemHstId")
    @Column("tst_item_hst_id")
    val tstItemHstId: String? = tstItemHstId

    @Column("hst_cd")
    val hstCd: String = hstCd

    @Column("hst_memo")
    val hstMemo: String? = hstMemo

    @Column("worker")
    val worker: String = worker

    @Column("work_dtime")
    val workDtime: LocalDateTime = workDtime

    @Column("lims_apply_cd")
    val limsApplyCd: String = limsApplyCd

    @Column("lims_apply_dtime")
    val limsApplyDtime: LocalDateTime? = limsApplyDtime

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("tst_req_path_cd")
    val tstReqPathCd: String? = tstReqPathCd

    @Column("tst_req_div_cd")
    val tstReqDivCd: String? = tstReqDivCd

    @Column("tst_req_stat_cd")
    val tstReqStatCd: String = tstReqStatCd

    @Column("spcm_cd")
    val spcmCd: String? = spcmCd

    @Column("emer_yn")
    val emerYn: Boolean = emerYn

    @Column("retst_num")
    val retstNum: Int = retstNum

    @Column("tst_stat1_cd")
    val tstStat1Cd: String = tstStat1Cd

    @Column("tst_stat2_cd")
    val tstStat2Cd: String = tstStat2Cd

    @Column("tst_rst_type_id")
    val tstRstTypeId: String = tstRstTypeId

    @Column("insure_price")
    val insurePrice: BigDecimal = insurePrice

    @Column("stnd_price")
    val stndPrice: BigDecimal = stndPrice

    @Column("crcy_cd")
    val crcyCd: String = crcyCd

    @Column("demand_charge")
    val demandCharge: BigDecimal = demandCharge

    @Column("supval")
    val supval: BigDecimal = supval

    @Column("addtax")
    val addtax: BigDecimal = addtax

    @Column("demand_price_update_yn")
    val demandPriceUpdateYn: Boolean = demandPriceUpdateYn

    @Column("demand_price_update_dtime")
    val demandPriceUpdateDtime: LocalDateTime? = demandPriceUpdateDtime

    @Column("closing_cd")
    val closingCd: String? = closingCd

    @Column("closing_dtime")
    val closingDtime: LocalDateTime? = closingDtime

    @Column("exrt_id")
    val exrtId: Long? = exrtId

    @Column("closing_demand_charge")
    val closingDemandCharge: BigDecimal? = closingDemandCharge

    @Column("closing_supval")
    val closingSupval: BigDecimal? = closingSupval

    @Column("closing_addtax")
    val closingAddtax: BigDecimal? = closingAddtax

    @Column("charge_change_cd")
    val chargeChangeCd: String? = chargeChangeCd

    @Column("closing_memo")
    val closingMemo: String? = closingMemo

    @Column("closing_user")
    val closingUser: String? = closingUser

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    companion object {
        fun from(tstItem: RbsTstItem, hstCd: String, hstMemo: String?, worker: String, workDtime: LocalDateTime): TstItemHst {
            return TstItemHst(
                tstItemHstId = null,
                hstCd = hstCd,
                hstMemo = hstMemo,
                worker = worker,
                workDtime = workDtime,
                limsApplyCd = "LACD_DRAFT",
                limsApplyDtime = null,
                tstReqDt = tstItem.tstReqDt,
                tstReqNo = tstItem.tstReqNo,
                tstCd = tstItem.tstCd,
                tstReqPathCd = tstItem.tstReqPathCd,
                tstReqDivCd = tstItem.tstReqDivCd,
                tstReqStatCd = tstItem.tstReqStatCd ?: "",
                spcmCd = tstItem.spcmCd,
                emerYn = tstItem.emerYn,
                retstNum = tstItem.retstNum,
                tstStat1Cd = tstItem.tstStat1Cd,
                tstStat2Cd = tstItem.tstStat2Cd,
                tstRstTypeId = tstItem.tstRstTypeId,
                insurePrice = tstItem.insurePrice,
                stndPrice = tstItem.stndPrice,
                crcyCd = tstItem.crcyCd,
                demandCharge = tstItem.demandCharge,
                supval = tstItem.supval,
                addtax = tstItem.addtax,
                demandPriceUpdateYn = tstItem.demandPriceUpdateYn,
                demandPriceUpdateDtime = tstItem.demandPriceUpdateDtime,
                closingCd = tstItem.closingCd,
                closingDtime = tstItem.closingDtime,
                exrtId = tstItem.exrtId,
                closingDemandCharge = tstItem.closingDemandCharge,
                closingSupval = tstItem.closingSupval,
                closingAddtax = tstItem.closingAddtax,
                chargeChangeCd = tstItem.chargeChangeCd,
                closingMemo = tstItem.closingMemo,
                closingUser = tstItem.closingUser,
                creator = tstItem.creator,
                createDtime = tstItem.createDtime,
                updater = worker,
                updateDtime = workDtime
            )
        }
    }
}
