package com.idrsys.ailis.fosales.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("sales_scm.scs_cust_mst")
class Cust(
    custMstId: String? = null,
    custCd: String,
    custNm: String,
    custDivCd: String,
    directAcctCd: String,
    rprsCustYn: Boolean = false,
    frgnAcctYn: Boolean,
    studyProjCustYn: Boolean = false,
    natnCd: String,
    useLangCd: String,
    crcyCd: String,
    custStatCd: String,
    reqPossYn: Boolean,
    custTypeCd: String,
    telNo: String? = null,
    zipcd: String? = null,
    addr1: String? = null,
    addr2: String? = null,
    billPublYn: Boolean = false,
    billAutoPublTargetYn: Boolean = false,
    addtaxInclYn: Boolean = false,
    taxDivCd: String = "TXDV_TX",
    rprsAcctBillCombPublYn: Boolean = true,
    gccStmtMethodCd: String,
    spcmPickupMethodCd: String? = null,
    invcEmailRecpYn: Boolean = false,
    outamtWritingYn: Boolean = false,
    sotOutputYn: Boolean = false,
    sotOutputQnty: Int = 0,
    rstNtcnRecpYn: Boolean = false,
    reqDivCd: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime,
) : Persistable<String> {

    @Id
    @Column("cust_mst_id")
    var custMstId: String? = custMstId

    @Column("cust_cd")
    var custCd: String = custCd

    @Column("cust_nm")
    var custNm: String = custNm

    @Column("cust_div_cd")
    var custDivCd: String = custDivCd

    @Column("direct_acct_cd")
    var directAcctCd: String = directAcctCd

    @Column("rprs_cust_yn")
    var rprsCustYn: Boolean = rprsCustYn

    @Column("frgn_acct_yn")
    var frgnAcctYn: Boolean = frgnAcctYn

    @Column("study_proj_cust_yn")
    var studyProjCustYn: Boolean = studyProjCustYn

    @Column("natn_cd")
    var natnCd: String = natnCd

    @Column("use_lang_cd")
    var useLangCd: String = useLangCd

    @Column("crcy_cd")
    var crcyCd: String = crcyCd

    @Column("cust_stat_cd")
    var custStatCd: String = custStatCd

    @Column("req_poss_yn")
    var reqPossYn: Boolean = reqPossYn

    @Column("cust_type_cd")
    var custTypeCd: String = custTypeCd

    @Column("tel_no")
    var telNo: String? = telNo

    @Column("zipcd")
    var zipcd: String? = zipcd

    @Column("addr1")
    var addr1: String? = addr1

    @Column("addr2")
    var addr2: String? = addr2

    @Column("bill_publ_yn")
    var billPublYn: Boolean = billPublYn

    @Column("bill_auto_publ_target_yn")
    var billAutoPublTargetYn: Boolean = billAutoPublTargetYn

    @Column("addtax_incl_yn")
    var addtaxInclYn: Boolean = addtaxInclYn

    @Column("tax_div_cd")
    var taxDivCd: String = taxDivCd

    @Column("rprs_acct_bill_comb_publ_yn")
    var rprsAcctBillCombPublYn: Boolean = rprsAcctBillCombPublYn

    @Column("gcc_stmt_method_cd")
    var gccStmtMethodCd: String = gccStmtMethodCd

    @Column("spcm_pickup_method_cd")
    var spcmPickupMethodCd: String? = spcmPickupMethodCd

    @Column("invc_email_recp_yn")
    var invcEmailRecpYn: Boolean = invcEmailRecpYn

    @Column("outamt_writing_yn")
    var outamtWritingYn: Boolean = outamtWritingYn

    @Column("sot_output_yn")
    var sotOutputYn: Boolean = sotOutputYn

    @Column("sot_output_qnty")
    var sotOutputQnty: Int = sotOutputQnty

    @Column("rst_ntcn_recp_yn")
    var rstNtcnRecpYn: Boolean = rstNtcnRecpYn

    @Column("req_div_cd")
    var reqDivCd: String = reqDivCd

    @Column("creator")
    var creator: String = creator

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime

    @Column("updater")
    var updater: String = updater

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        _isNew = true
    }

    fun update(
        custNm: String,
        telNo: String?,
        zipcd: String?,
        addr1: String?,
        addr2: String?,
        updater: String,
    ) {
        this.custNm = custNm
        this.telNo = telNo
        this.zipcd = zipcd
        this.addr1 = addr1
        this.addr2 = addr2
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    override fun getId(): String? = custMstId
    override fun isNew(): Boolean = _isNew
}
