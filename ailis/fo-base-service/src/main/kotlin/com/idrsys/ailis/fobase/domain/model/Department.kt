package com.idrsys.ailis.fobase.domain.model

import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("base_scm.cco_dept")
class Department(
    deptCd: String,
    upDeptCd: String?,
    deptNm: String,
    deptAbbrNm: String?,
    deptEngNm: String?,
    deptEngAbbrNm: String?,
    deptLvl: Int,
    sortOrder: Int,
    deptheadId: String?,
    locDivCd: String?,
    deptOpenDt: LocalDate?,
    deptCloseDt: LocalDate?,
    telNo: String?,
    faxNo: String?,
    zipcd: String?,
    addr1: String?,
    addr2: String?,
    bzoffiCd: String?,
    useYn: Boolean,
    barcodeStartNo: String?,
    barcodeEndNo: String?,
    branchBcd: String?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {
    @Id
    @Column("dept_cd")
    val deptCd: String = deptCd

    @Column("up_dept_cd")
    var upDeptCd: String? = upDeptCd
        private set

    @Column("dept_nm")
    var deptNm: String = deptNm
        private set

    @Column("dept_abbr_nm")
    var deptAbbrNm: String? = deptAbbrNm
        private set

    @Column("dept_eng_nm")
    var deptEngNm: String? = deptEngNm
        private set

    @Column("dept_eng_abbr_nm")
    var deptEngAbbrNm: String? = deptEngAbbrNm
        private set

    @Column("dept_lvl")
    var deptLvl: Int = deptLvl
        private set

    @Column("sort_order")
    var sortOrder: Int = sortOrder
        private set

    @Column("depthead_id")
    var deptheadId: String? = deptheadId
        private set

    @Column("loc_div_cd")
    var locDivCd: String? = locDivCd
        private set

    @Column("dept_open_dt")
    var deptOpenDt: LocalDate? = deptOpenDt
        private set

    @Column("dept_close_dt")
    var deptCloseDt: LocalDate? = deptCloseDt
        private set

    @Column("tel_no")
    var telNo: String? = telNo
        private set

    @Column("fax_no")
    var faxNo: String? = faxNo
        private set

    @Column("zipcd")
    var zipcd: String? = zipcd
        private set

    @Column("addr1")
    var addr1: String? = addr1
        private set

    @Column("addr2")
    var addr2: String? = addr2
        private set

    @Column("bzoffi_cd")
    var bzoffiCd: String? = bzoffiCd
        private set

    @Column("use_yn")
    var useYn: Boolean = useYn
        private set

    @Column("barcode_start_no")
    var barcodeStartNo: String? = barcodeStartNo
        private set

    @Column("barcode_end_no")
    var barcodeEndNo: String? = barcodeEndNo
        private set

    @Column("branch_bcd")
    var branchBcd: String? = branchBcd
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

    override fun getId(): String = deptCd

    override fun isNew(): Boolean = _isNew

    fun update(command: DepartmentUpdateCommand, updater: String) {
        this.upDeptCd = command.upDeptCd
        this.deptNm = command.deptNm
        this.deptAbbrNm = command.deptAbbrNm
        this.deptEngNm = command.deptEngNm
        this.deptEngAbbrNm = command.deptEngAbbrNm
        this.deptLvl = command.deptLvl
        this.sortOrder = command.sortOrder
        this.deptheadId = command.deptheadId
        this.locDivCd = command.locDivCd
        this.deptOpenDt = command.deptOpenDt
        this.deptCloseDt = command.deptCloseDt
        this.telNo = command.telNo
        this.faxNo = command.faxNo
        this.zipcd = command.zipcd
        this.addr1 = command.addr1
        this.addr2 = command.addr2
        this.bzoffiCd = command.bzoffiCd
        this.useYn = command.useYn
        this.barcodeStartNo = command.barcodeStartNo
        this.barcodeEndNo = command.barcodeEndNo
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
