package com.idrsys.ailis.sales.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * CollectionBillDetailHst (수금상세이력) Entity
 *
 * Snapshot history for each CollectionBillDetail change.
 * Mirrors the sbl_colbill_hst signature: UUID PK + hst_cd/hst_memo/worker/work_dtime.
 * hst_cd values: HST_C (등록), HST_D (삭제) — detail uses wholesale replace so HST_M is not used.
 */
@Table("sales_scm.sbl_colbill_detail_hst")
class CollectionBillDetailHst(
    colbillDetailHstId: String? = null,
    hstCd: String,
    hstMemo: String,
    worker: String,
    workDtime: LocalDateTime,
    colbillDetailId: String,
    colbillId: String,
    custCd: String,
    payAmt: BigDecimal,
    remark: String?,
    updateReason: String?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime,
) {
    @Id
    @UuidGeneratedId(idFieldName = "colbillDetailHstId")
    @Column("colbill_detail_hst_id")
    val colbillDetailHstId: String? = colbillDetailHstId

    @Column("hst_cd")
    val hstCd: String = hstCd

    @Column("hst_memo")
    val hstMemo: String = hstMemo

    @Column("worker")
    val worker: String = worker

    @Column("work_dtime")
    val workDtime: LocalDateTime = workDtime

    @Column("colbill_detail_id")
    val colbillDetailId: String = colbillDetailId

    @Column("colbill_id")
    val colbillId: String = colbillId

    @Column("cust_cd")
    val custCd: String = custCd

    @Column("pay_amt")
    val payAmt: BigDecimal = payAmt

    @Column("remark")
    val remark: String? = remark

    @Column("update_reason")
    val updateReason: String? = updateReason

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    companion object {
        fun of(
            detail: CollectionBillDetail,
            hstCd: String,
            hstMemo: String,
            worker: String,
            workDtime: LocalDateTime,
        ): CollectionBillDetailHst = CollectionBillDetailHst(
            hstCd = hstCd,
            hstMemo = hstMemo,
            worker = worker,
            workDtime = workDtime,
            colbillDetailId = detail.colbillDetailId!!,
            colbillId = detail.colbillId,
            custCd = detail.custCd,
            payAmt = detail.payAmt,
            remark = detail.remark,
            updateReason = null,
            creator = detail.creator,
            createDtime = detail.createDtime,
            updater = detail.updater,
            updateDtime = detail.updateDtime,
        )
    }
}
