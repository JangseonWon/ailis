package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.domain.enums.ApprovalStatus
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_amt_chg")
class AmtChg(
    amtChgId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    beforeChangePrice: BigDecimal?,
    afterChangePrice: BigDecimal?,
    priceChangeCd: String?,
    tstItemSetYn: Boolean?,
    apprInfoNo: Long?,
    apprSubmsEmpNo: String?,
    apprSubmsDtime: LocalDateTime?,
    currApprSeq: Int?,
    lastApprStatCd: String?,
    apprLvlCd: String?,
    oldTstReqDt: LocalDate?,
    oldTstReqNo: Long?,
    remark: String?,
    beforeSupval: BigDecimal?,
    beforeAddtax: BigDecimal?,
    afterSupval: BigDecimal?,
    afterAddtax: BigDecimal?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "amtChgId")
    @Column("amt_chg_id")
    val amtChgId: String? = amtChgId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("before_change_price")
    var beforeChangePrice: BigDecimal? = beforeChangePrice
        private set

    @Column("after_change_price")
    var afterChangePrice: BigDecimal? = afterChangePrice
        private set

    @Column("price_change_cd")
    var priceChangeCd: String? = priceChangeCd
        private set

    @Column("tst_item_set_yn")
    var tstItemSetYn: Boolean? = tstItemSetYn
        private set

    @Column("appr_info_no")
    var apprInfoNo: Long? = apprInfoNo
        private set

    @Column("appr_subms_emp_no")
    var apprSubmsEmpNo: String? = apprSubmsEmpNo
        private set

    @Column("appr_subms_dtime")
    var apprSubmsDtime: LocalDateTime? = apprSubmsDtime
        private set

    @Column("curr_appr_seq")
    var currApprSeq: Int? = currApprSeq
        private set

    @Column("last_appr_stat_cd")
    var lastApprStatCd: String? = lastApprStatCd
        private set

    @Column("appr_lvl_cd")
    var apprLvlCd: String? = apprLvlCd
        private set

    @Column("old_tst_req_dt")
    var oldTstReqDt: LocalDate? = oldTstReqDt
        private set

    @Column("old_tst_req_no")
    var oldTstReqNo: Long? = oldTstReqNo
        private set

    @Column("remark")
    var remark: String? = remark
        private set

    @Column("before_supval")
    var beforeSupval: BigDecimal? = beforeSupval
        private set

    @Column("before_addtax")
    var beforeAddtax: BigDecimal? = beforeAddtax
        private set

    @Column("after_supval")
    var afterSupval: BigDecimal? = afterSupval
        private set

    @Column("after_addtax")
    var afterAddtax: BigDecimal? = afterAddtax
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

    /**
     * 수정 (의뢰 정보는 변경 불가, LAST_T 상태에서만 호출)
     */
    fun update(
        beforeChangePrice: BigDecimal?,
        afterChangePrice: BigDecimal?,
        priceChangeCd: String?,
        oldTstReqDt: LocalDate?,
        oldTstReqNo: Long?,
        remark: String?,
        beforeSupval: BigDecimal?,
        beforeAddtax: BigDecimal?,
        afterSupval: BigDecimal?,
        afterAddtax: BigDecimal?,
        updater: String
    ) {
        this.beforeChangePrice = beforeChangePrice
        this.afterChangePrice = afterChangePrice
        this.priceChangeCd = priceChangeCd
        this.oldTstReqDt = oldTstReqDt
        this.oldTstReqNo = oldTstReqNo
        this.remark = remark
        this.beforeSupval = beforeSupval
        this.beforeAddtax = beforeAddtax
        this.afterSupval = afterSupval
        this.afterAddtax = afterAddtax
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    companion object {
        fun create(
            tstReqDt: LocalDate,
            tstReqNo: Long,
            tstCd: String,
            beforeChangePrice: BigDecimal?,
            afterChangePrice: BigDecimal?,
            priceChangeCd: String?,
            oldTstReqDt: LocalDate?,
            oldTstReqNo: Long?,
            remark: String?,
            beforeSupval: BigDecimal?,
            beforeAddtax: BigDecimal?,
            afterSupval: BigDecimal?,
            afterAddtax: BigDecimal?,
            creator: String
        ): AmtChg {
            val now = LocalDateTime.now()
            return AmtChg(
                amtChgId = null,
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                beforeChangePrice = beforeChangePrice,
                afterChangePrice = afterChangePrice,
                priceChangeCd = priceChangeCd,
                tstItemSetYn = false,
                apprInfoNo = null,
                apprSubmsEmpNo = null,
                apprSubmsDtime = null,
                currApprSeq = null,
                lastApprStatCd = ApprovalStatus.TEMPORARY.code,
                apprLvlCd = null,
                oldTstReqDt = oldTstReqDt,
                oldTstReqNo = oldTstReqNo,
                remark = remark,
                beforeSupval = beforeSupval,
                beforeAddtax = beforeAddtax,
                afterSupval = afterSupval,
                afterAddtax = afterAddtax,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
        }
    }
}
