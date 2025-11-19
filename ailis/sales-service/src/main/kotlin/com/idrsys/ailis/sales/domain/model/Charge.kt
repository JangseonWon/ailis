package com.idrsys.ailis.sales.domain.model

import com.idrsys.ailis.sales.application.dto.request.charge.ChargeCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("sales_scm.scs_cust_charge")
class Charge(
    custChargeId: String? = null,
    custMstId: String? = null,
    custCd: String,
    applyStartDt: LocalDate,
    applyEndDt: LocalDate,
    tstCd: String,
    crcyCd: String,
    stndPrice: Long? = null,
    specialCharge: Long,
    supval: Long? = null,
    addtax: Long? = null,
    remark: String? = null,
    apprInfoId: String? = null,
    currApprSeq: Int? = null,
    apprSubmsEmpNo: String? = null,
    apprSubmsDtime: LocalDateTime? = null,
    lastApprStatCd: String,
    apprLvlCd: String? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime,
) : Persistable<String> {

    @Id
    @UuidGeneratedId(idFieldName = "custChargeId")
    @Column("cust_charge_id")
    val custChargeId: String? = custChargeId

    @Column("cust_mst_id")
    var custMstId: String? = custMstId
        private set

    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("apply_start_dt")
    var applyStartDt: LocalDate = applyStartDt
        private set

    @Column("apply_end_dt")
    var applyEndDt: LocalDate = applyEndDt
        private set

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("crcy_cd")
    var crcyCd: String = crcyCd
        private set

    @Column("stnd_price")
    var stndPrice: Long? = stndPrice
        private set

    @Column("special_charge")
    var specialCharge: Long = specialCharge
        private set

    @Column("supval")
    var supval: Long? = supval
        private set

    @Column("addtax")
    var addtax: Long? = addtax
        private set

    @Column("remark")
    var remark: String? = remark
        private set

    @Column("appr_info_id")
    var apprInfoId: String? = apprInfoId
        private set

    @Column("curr_appr_seq")
    var currApprSeq: Int? = currApprSeq
        private set

    @Column("appr_subms_emp_no")
    var apprSubmsEmpNo: String? = apprSubmsEmpNo
        private set

    @Column("appr_subms_dtime")
    var apprSubmsDtime: LocalDateTime? = apprSubmsDtime
        private set

    @Column("last_appr_stat_cd")
    var lastApprStatCd: String = lastApprStatCd
        private set

    @Column("appr_lvl_cd")
    var apprLvlCd: String? = apprLvlCd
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

    override fun getId(): String? = custChargeId

    override fun isNew(): Boolean = _isNew

    fun update(command: ChargeCommand, updater: String) {
        this.custMstId = command.custMstId
        this.custCd = command.custCd
        this.applyStartDt = command.applyStartDt
        this.applyEndDt = command.applyEndDt
        this.tstCd = command.tstCd
        this.crcyCd = command.crcyCd
        this.stndPrice = command.stndPrice
        this.specialCharge = command.specialCharge
        this.supval = command.supval
        this.addtax = command.addtax
        this.remark = command.remark
        this.apprInfoId = command.apprInfoId
        this.currApprSeq = command.currApprSeq
        this.apprSubmsEmpNo = command.apprSubmsEmpNo
        this.apprSubmsDtime = command.apprSubmsDtime
        this.lastApprStatCd = command.lastApprStatCd
        this.apprLvlCd = command.apprLvlCd
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
