package com.idrsys.ailis.sales.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * CollectionBillDetail (수금상세) Entity
 *
 * Represents the per-customer breakdown of a single collection bill (sbl_colbill).
 * A colbill master may be split across multiple group members (대표 + 부속거래처).
 *
 * Business Rules:
 * - UK constraint: (colbill_id, cust_cd) — one row per colbill per customer
 * - Sum of pay_amt across details must equal master colbill.pay_amt
 * - cust_cd may be the 대표 itself or any 부속거래처 in the same billing group
 * - Details are replaced wholesale on update (delete-all-then-insert pattern)
 */
@Table("sales_scm.sbl_colbill_detail")
class CollectionBillDetail(
    colbillDetailId: String?,
    colbillId: String,
    custCd: String,
    payAmt: BigDecimal,
    remark: String? = null,
    creator: String,
    createDtime: LocalDateTime = LocalDateTime.now(),
    updater: String = creator,
    updateDtime: LocalDateTime = LocalDateTime.now()
) : Persistable<String> {

    @Id
    @UuidGeneratedId(idFieldName = "colbillDetailId")
    @Column("colbill_detail_id")
    val colbillDetailId: String? = colbillDetailId

    @Column("colbill_id")
    val colbillId: String = colbillId

    @Column("cust_cd")
    val custCd: String = custCd

    @Column("pay_amt")
    var payAmt: BigDecimal = payAmt
        private set

    @Column("remark")
    var remark: String? = remark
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

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    fun setAsExisting() {
        this._isNew = false
    }

    override fun getId(): String? = colbillDetailId
    override fun isNew(): Boolean = _isNew

    fun update(payAmt: BigDecimal, remark: String?, updater: String) {
        this.payAmt = payAmt
        this.remark = remark
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
