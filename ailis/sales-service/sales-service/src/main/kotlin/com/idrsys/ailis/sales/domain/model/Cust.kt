package com.idrsys.ailis.sales.domain.model

import com.idrsys.ailis.sales.application.dto.cust.CustUpdateCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("sales_scm.scs_cust_mst")
class Cust(
    // 기본정보
    custMstId: String? = null,               // 고객마스터 UUID
    custCd: String,                 // 고객코드
    custNm: String,                 // 고객명
    custDivCd: String,              // 고객구분코드      직접거래처여부 : 직접거래처 / 재수탁거래처
    directAcctCd: String,           // 직접거래처코드
    directAcctAcctCd: String?,       // 직접거래처거래처코드 인터페이스용
    rprsNm: String?,                 // 대표자명
    rstOutputCustNm: String?,       // 결과지출력고객명
    careInstId: String?,             // 요양기관ID  ->  심평원명    scs_hosp_mst
    custTypeCd: String,             // 고객유형코드
    bzoffiCd: String?,               // 영업소코드
    bzoffiPicId: String?,            // 영업소담당자ID
    custStatCd: String,             // 고객상태코드
    reqPossYn: Boolean = true,             // 의뢰가능여부
    rprsCustYn: Boolean = false,            // 대표고객여부
    rprsCustCd: String?,             // 대표고객코드
    studyProjCustYn: Boolean = false,       // 연구과제고객여부
    studyProjNm: String?,            // 연구과제명
    asrtCd: String?,                 // 종별코드
    careInstNo: String?,             // 요양기관번호
    telNo: String?,                 // 전화번호
    faxNo: String?,                 // 팩스번호
    zipcd: String?,                  // 우편번호
    addr1: String?,                  // 주소1
    addr2: String?,                  // 주소2
    reqDivCd: String?,               // 의뢰구분코드 (공통코드 RQDV)
    atchFileGrupId: String?,         // 첨부파일그룹아이디
    reqPossTstLimitYn: Boolean? = false,     // 의뢰가능검사제한여부
    // 사업자등록정보
    bizrno: String?,                 // 사업자번호
    sapCustCd: String?,              // SAP고객코드
    corpNo: String?,                 // 법인번호
    biznm: String?,                  // 사업자명
    bztp: String?,                   // 업종
    bzse: String?,                   // 업태
    bizregRprsNm: String?,           // 사업자등록대표자명
    openDt: LocalDate?,              // 개업일
    // 수금/정산/계산서정보
    billPublYn: Boolean = false,            // 계산서발행여부
    addtaxInclYn: Boolean = false,          // 부가세포함여부
    billPic: String?,                // 계산서담당자
    billPicEmaiAddr: String?,        // 계산서담당자이메일주소
    billPicTelno: String?,           // 계산서담당자전화번호
    billPublDt: Int?,                // 계산서발행일자
    payRtday: Int?,                  // 결제회전일
    payPlanDt: Int?,                 // 결제예정일
    payMethodCd: String?,            // 결제방법코드
    billAutoPublTargetYn: Boolean = false,  // 계산서자동발행대상여부
    gccStmtMethodCd: String,        // GCC명세서방법코드   -> Cell정산방식
    spcmPickupMethodCd: String?,     // 검체픽업방법코드
    gcgPickupPicEmpNo: String?,      // GCG픽업담당자사원번호  -> Genome 수거 담당자 user 기본역할=수거
    outamtWritingYn: Boolean = false,       // 미수금표기여부
    // 해외거래처정보
    frgnAcctYn: Boolean = false,            // 해외거래처여부
    natnCd: String,                 // 국가코드
    useLangCd: String,              // 사용언어코드
    crcyCd: String,                 // 통화코드
    //기타
    custGradeCd: String?,            // 고객등급코드
    branchCd: String?,               // 지사코드
    hpUrl: String?,                  // 홈페이지URL
    taxDivCd: String,               // 세금구분코드
    rprsAcctBillCombPublYn: Boolean = false,// 대표계정계산서통합발행여부
    truncUnitCd: String?,            // 절사단위코드
    invcEmailRecpYn: Boolean = false,        // 인보이스이메일수신여부
    invcRecpEmailAddr: String?,      // 인보이스수신이메일주소
    sotOutputYn: Boolean = false,           // SOT출력여부
    sotOutputQnty: Int,             // SOT출력수량
    rstNtcnRecpYn: Boolean = false,          // 결과알림수신여부
    rstNtcnRecpEmailAddr: String?,   // 결과알림수신이메일주소
    reqMethodCd: String?,           // 의뢰메소드(방법)코드
    reqIfTypeCd: String?,           // 의뢰연동유형코드
    excelReqProcCd: String = "ERPC_RV",  // 엑셀의뢰처리방식코드

    extnAuthKey: String?,           // 외부기관인증key

    // 테이블공통
    creator: String,                // 생성자
    createDtime: LocalDateTime,     // 생성일시
    updater: String,                // 수정자
    updateDtime: LocalDateTime,      // 수정일시

    // 담당자 정보
    gcAcctPicId: String?,
    gcAcctPicNm: String?,
    gcAcctPicTelno: String?
) {
    @Id
    @UuidGeneratedId(idFieldName = "custMstId")
    @Column("cust_mst_id")
    val custMstId: String? = custMstId

    // 기본정보
    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("cust_nm")
    var custNm: String = custNm
        private set

    @Column("cust_div_cd")
    var custDivCd: String = custDivCd
        private set

    @Column("direct_acct_cd")
    var directAcctCd: String = directAcctCd
        private set

    @Column("direct_acct_acct_cd")
    var directAcctAcctCd: String? = directAcctAcctCd
        private set

    @Column("rprs_nm")
    var rprsNm: String? = rprsNm
        private set

    @Column("rst_output_cust_nm")
    var rstOutputCustNm: String? = rstOutputCustNm
        private set

    @Column("care_inst_id")
    var careInstId: String? = careInstId
        private set

    @Column("cust_type_cd")
    var custTypeCd: String = custTypeCd
        private set

    @Column("bzoffi_cd")
    var bzoffiCd: String? = bzoffiCd
        private set

    @Column("bzoffi_pic_id")
    var bzoffiPicId: String? = bzoffiPicId
        private set

    @Column("cust_stat_cd")
    var custStatCd: String = custStatCd
        private set

    @Column("req_poss_yn")
    var reqPossYn: Boolean = reqPossYn
        private set

    @Column("rprs_cust_yn")
    var rprsCustYn: Boolean = rprsCustYn
        private set

    @Column("rprs_cust_cd")
    var rprsCustCd: String? = rprsCustCd
        private set

    @Column("study_proj_cust_yn")
    var studyProjCustYn: Boolean = studyProjCustYn
        private set

    @Column("study_proj_nm")
    var studyProjNm: String? = studyProjNm
        private set

    @Column("asrt_cd")
    var asrtCd: String? = asrtCd
        private set

    @Column("care_inst_no")
    var careInstNo: String? = careInstNo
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

    @Column("req_div_cd")
    var reqDivCd: String? = reqDivCd
        private set

    // 사업자등록정보
    @Column("bizrno")
    var bizrno: String? = bizrno
        private set

    @Column("sap_cust_cd")
    var sapCustCd: String? = sapCustCd
        private set

    @Column("corp_no")
    var corpNo: String? = corpNo
        private set

    @Column("biznm")
    var biznm: String? = biznm
        private set

    @Column("bztp")
    var bztp: String? = bztp
        private set

    @Column("bzse")
    var bzse: String? = bzse
        private set

    @Column("bizreg_rprs_nm")
    var bizregRprsNm: String? = bizregRprsNm
        private set

    @Column("open_dt")
    var openDt: LocalDate? = openDt
        private set

    // 수금/정산/계산서정보
    @Column("bill_publ_yn")
    var billPublYn: Boolean = billPublYn
        private set

    @Column("addtax_incl_yn")
    var addtaxInclYn: Boolean = addtaxInclYn
        private set

    @Column("bill_pic")
    var billPic: String? = billPic
        private set

    @Column("bill_pic_emai_addr")
    var billPicEmaiAddr: String? = billPicEmaiAddr
        private set

    @Column("bill_pic_telno")
    var billPicTelno: String? = billPicTelno
        private set

    @Column("bill_publ_dt")
    var billPublDt: Int? = billPublDt
        private set

    @Column("pay_rtday")
    var payRtday: Int? = payRtday
        private set

    @Column("pay_plan_dt")
    var payPlanDt: Int? = payPlanDt
        private set

    @Column("pay_method_cd")
    var payMethodCd: String? = payMethodCd
        private set

    @Column("bill_auto_publ_target_yn")
    var billAutoPublTargetYn: Boolean = billAutoPublTargetYn
        private set

    @Column("gcc_stmt_method_cd")
    var gccStmtMethodCd: String = gccStmtMethodCd
        private set

    @Column("spcm_pickup_method_cd")
    var spcmPickupMethodCd: String? = spcmPickupMethodCd
        private set

    @Column("gcg_pickup_pic_emp_no")
    var gcgPickupPicEmpNo: String? = gcgPickupPicEmpNo
        private set

    @Column("outamt_writing_yn")
    var outamtWritingYn: Boolean = outamtWritingYn
        private set

    // 해외거래처정보
    @Column("frgn_acct_yn")
    var frgnAcctYn: Boolean = frgnAcctYn
        private set

    @Column("natn_cd")
    var natnCd: String = natnCd
        private set

    @Column("use_lang_cd")
    var useLangCd: String = useLangCd
        private set

    @Column("crcy_cd")
    var crcyCd: String = crcyCd
        private set

    //기타
    @Column("cust_grade_cd")
    var custGradeCd: String? = custGradeCd
        private set

    @Column("branch_cd")
    var branchCd: String? = branchCd
        private set

    @Column("hp_url")
    var hpUrl: String? = hpUrl
        private set

    @Column("tax_div_cd")
    var taxDivCd: String = taxDivCd
        private set

    @Column("rprs_acct_bill_comb_publ_yn")
    var rprsAcctBillCombPublYn: Boolean = rprsAcctBillCombPublYn
        private set

    @Column("trunc_unit_cd")
    var truncUnitCd: String? = truncUnitCd
        private set

    @Column("invc_email_recp_yn")
    var invcEmailRecpYn: Boolean = invcEmailRecpYn
        private set

    @Column("invc_recp_email_addr")
    var invcRecpEmailAddr: String? = invcRecpEmailAddr
        private set

    @Column("sot_output_yn")
    var sotOutputYn: Boolean = sotOutputYn
        private set

    @Column("sot_output_qnty")
    var sotOutputQnty: Int = sotOutputQnty
        private set

    @Column("rst_ntcn_recp_yn")
    var rstNtcnRecpYn: Boolean = rstNtcnRecpYn
        private set

    @Column("rst_ntcn_recp_email_addr")
    var rstNtcnRecpEmailAddr: String? = rstNtcnRecpEmailAddr
        private set

    @Column("req_method_cd")
    var reqMethodCd: String? = reqMethodCd
        private set

    @Column("req_if_type_cd")
    var reqIfTypeCd: String? = reqIfTypeCd
        private set

    @Column("excel_req_proc_cd")
    var excelReqProcCd: String = excelReqProcCd
        private set

    @Column("atch_file_grup_id")
    var atchFileGrupId: String? = atchFileGrupId
        private set

    @Column("req_poss_tst_limit_yn")
    var reqPossTstLimitYn: Boolean? = reqPossTstLimitYn
        private set

    @Column("extn_auth_key")
    var extnAuthKey: String? = extnAuthKey
        private set

    // 담당자 정보 매핑 (추가)
    @Column("gc_acct_pic_id")
    var gcAcctPicId: String? = gcAcctPicId
        private set

    @Column("gc_acct_pic_nm")
    var gcAcctPicNm: String? = gcAcctPicNm
        private set

    @Column("gc_acct_pic_telno")
    var gcAcctPicTelno: String? = gcAcctPicTelno
        private set

    // 테이블공통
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

    fun update(command: CustUpdateCommand, updater: String) {
        // 기본정보
        this.custCd = command.custCd
        this.custNm = command.custNm
        this.custDivCd = command.custDivCd
        this.directAcctCd = command.directAcctCd
        this.directAcctAcctCd = command.directAcctAcctCd
        this.rprsNm = command.rprsNm
        this.rstOutputCustNm = command.rstOutputCustNm
        this.careInstId = command.careInstId
        this.custTypeCd = command.custTypeCd
        this.bzoffiCd = command.bzoffiCd
        this.bzoffiPicId = command.bzoffiPicId
        this.custStatCd = command.custStatCd
        this.reqPossYn = command.reqPossYn
        this.rprsCustYn = command.rprsCustYn
        this.rprsCustCd = command.rprsCustCd
        this.studyProjCustYn = command.studyProjCustYn
        this.studyProjNm = command.studyProjNm
        this.asrtCd = command.asrtCd
        this.careInstNo = command.careInstNo
        this.telNo = command.telNo
        this.faxNo = command.faxNo
        this.zipcd = command.zipcd
        this.addr1 = command.addr1
        this.addr2 = command.addr2
        this.reqDivCd = command.reqDivCd
        // 사업자등록정보
        this.bizrno = command.bizrno
        this.sapCustCd = command.sapCustCd
        this.corpNo = command.corpNo
        this.biznm = command.biznm
        this.bztp = command.bztp
        this.bzse = command.bzse
        this.bizregRprsNm = command.bizregRprsNm
        this.openDt = command.openDt
        // 수금/정산/계산서정보
        this.billPublYn = command.billPublYn
        this.addtaxInclYn = command.addtaxInclYn
        this.billPic = command.billPic
        this.billPicEmaiAddr = command.billPicEmaiAddr
        this.billPicTelno = command.billPicTelno
        this.billPublDt = command.billPublDt
        this.payRtday = command.payRtday
        this.payPlanDt = command.payPlanDt
        this.payMethodCd = command.payMethodCd
        this.billAutoPublTargetYn = command.billAutoPublTargetYn
        this.gccStmtMethodCd = command.gccStmtMethodCd
        this.spcmPickupMethodCd = command.spcmPickupMethodCd
        this.gcgPickupPicEmpNo = command.gcgPickupPicEmpNo
        this.outamtWritingYn = command.outamtWritingYn
        // 해외거래처정보
        this.frgnAcctYn = command.frgnAcctYn
        this.natnCd = command.natnCd
        this.useLangCd = command.useLangCd
        this.crcyCd = command.crcyCd
        //기타
        this.custGradeCd = command.custGradeCd
        this.branchCd = command.branchCd
        this.hpUrl = command.hpUrl
        this.taxDivCd = command.taxDivCd
        this.rprsAcctBillCombPublYn = command.rprsAcctBillCombPublYn
        this.truncUnitCd = command.truncUnitCd
        this.invcEmailRecpYn = command.invcEmailRecpYn
        this.invcRecpEmailAddr = command.invcRecpEmailAddr
        this.sotOutputYn = command.sotOutputYn
        this.sotOutputQnty = command.sotOutputQnty
        this.rstNtcnRecpYn = command.rstNtcnRecpYn
        this.rstNtcnRecpEmailAddr = command.rstNtcnRecpEmailAddr
        this.reqMethodCd = command.reqMethodCd
        this.reqIfTypeCd = command.reqIfTypeCd
        this.excelReqProcCd = command.excelReqProcCd ?: "ERPC_RV"
        this.atchFileGrupId = command.atchFileGrupId
        this.reqPossTstLimitYn = command.reqPossTstLimitYn
        // 담당자 정보 업데이트
        this.gcAcctPicId = command.gcAcctPicId
        this.gcAcctPicNm = command.gcAcctPicNm
        this.gcAcctPicTelno = command.gcAcctPicTelno
        // 테이블공통
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun updateReqPossTstLimitYn(newReqPossTstLimitYn: Boolean?, updater: String) {
        this.reqPossTstLimitYn = newReqPossTstLimitYn
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun updateAtchFileGrupId(newAtchFileGrupId: String?, updater: String) {
        this.atchFileGrupId = newAtchFileGrupId
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun updateReqIfMethod(newReqMethodCd: String?, newReqIfTypeCd: String?, newExcelReqProcCd: String?, updater: String) {
        this.reqMethodCd = newReqMethodCd
        this.reqIfTypeCd = newReqIfTypeCd
        newExcelReqProcCd?.let { this.excelReqProcCd = it }
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun updateCust(command: CustUpdateCommand, updater: String) {

        // 기본정보
        updateIfNotNull(command.custCd) { custCd = it }
        updateIfNotNull(command.custNm) { custNm = it }
        updateIfNotNull(command.custDivCd) { custDivCd = it }
        updateIfNotNull(command.directAcctCd) { directAcctCd = it }
        updateIfNotNull(command.directAcctAcctCd) { directAcctAcctCd = it }
        updateIfNotNull(command.rprsNm) { rprsNm = it }
        updateIfNotNull(command.rstOutputCustNm) { rstOutputCustNm = it }
        updateIfNotNull(command.careInstId) { careInstId = it }
        updateIfNotNull(command.custTypeCd) { custTypeCd = it }
        updateIfNotNull(command.bzoffiCd) { bzoffiCd = it }
        updateIfNotNull(command.bzoffiPicId) { bzoffiPicId = it }
        updateIfNotNull(command.custStatCd) { custStatCd = it }

        updateIfNotNull(command.reqPossYn) { reqPossYn = it }
        updateIfNotNull(command.rprsCustYn) { rprsCustYn = it }
        updateIfNotNull(command.rprsCustCd) { rprsCustCd = it }
        updateIfNotNull(command.studyProjCustYn) { studyProjCustYn = it }
        updateIfNotNull(command.studyProjNm) { studyProjNm = it }

        updateIfNotNull(command.asrtCd) { asrtCd = it }
        updateIfNotNull(command.careInstNo) { careInstNo = it }
        updateIfNotNull(command.telNo) { telNo = it }
        updateIfNotNull(command.faxNo) { faxNo = it }
        updateIfNotNull(command.zipcd) { zipcd = it }
        updateIfNotNull(command.addr1) { addr1 = it }
        updateIfNotNull(command.addr2) { addr2 = it }
        updateIfNotNull(command.reqDivCd) { reqDivCd = it }

        // 사업자등록정보
        updateIfNotNull(command.bizrno) { bizrno = it }
        updateIfNotNull(command.sapCustCd) { sapCustCd = it }
        updateIfNotNull(command.corpNo) { corpNo = it }
        updateIfNotNull(command.biznm) { biznm = it }
        updateIfNotNull(command.bztp) { bztp = it }
        updateIfNotNull(command.bzse) { bzse = it }
        updateIfNotNull(command.bizregRprsNm) { bizregRprsNm = it }
        updateIfNotNull(command.openDt) { openDt = it }

        // 수금/정산/계산서
        updateIfNotNull(command.billPublYn) { billPublYn = it }
        updateIfNotNull(command.addtaxInclYn) { addtaxInclYn = it }
        updateIfNotNull(command.billPic) { billPic = it }
        updateIfNotNull(command.billPicEmaiAddr) { billPicEmaiAddr = it }
        updateIfNotNull(command.billPicTelno) { billPicTelno = it }
        updateIfNotNull(command.billPublDt) { billPublDt = it }
        updateIfNotNull(command.payRtday) { payRtday = it }
        updateIfNotNull(command.payPlanDt) { payPlanDt = it }
        updateIfNotNull(command.payMethodCd) { payMethodCd = it }
        updateIfNotNull(command.billAutoPublTargetYn) { billAutoPublTargetYn = it }
        updateIfNotNull(command.gccStmtMethodCd) { gccStmtMethodCd = it }
        updateIfNotNull(command.spcmPickupMethodCd) { spcmPickupMethodCd = it }
        updateIfNotNull(command.gcgPickupPicEmpNo) { gcgPickupPicEmpNo = it }
        updateIfNotNull(command.outamtWritingYn) { outamtWritingYn = it }

        // 해외거래처
        updateIfNotNull(command.frgnAcctYn) { frgnAcctYn = it }
        updateIfNotNull(command.natnCd) { natnCd = it }
        updateIfNotNull(command.useLangCd) { useLangCd = it }
        updateIfNotNull(command.crcyCd) { crcyCd = it }

        // 기타
        updateIfNotNull(command.custGradeCd) { custGradeCd = it }
        updateIfNotNull(command.branchCd) { branchCd = it }
        updateIfNotNull(command.hpUrl) { hpUrl = it }
        updateIfNotNull(command.taxDivCd) { taxDivCd = it }
        updateIfNotNull(command.rprsAcctBillCombPublYn) { rprsAcctBillCombPublYn = it }
        updateIfNotNull(command.truncUnitCd) { truncUnitCd = it }
        updateIfNotNull(command.invcEmailRecpYn) { invcEmailRecpYn = it }
        updateIfNotNull(command.invcRecpEmailAddr) { invcRecpEmailAddr = it }
        updateIfNotNull(command.sotOutputYn) { sotOutputYn = it }
        updateIfNotNull(command.sotOutputQnty) { sotOutputQnty = it }
        updateIfNotNull(command.rstNtcnRecpYn) { rstNtcnRecpYn = it }
        updateIfNotNull(command.rstNtcnRecpEmailAddr) { rstNtcnRecpEmailAddr = it }
        updateIfNotNull(command.reqMethodCd) { reqMethodCd = it }
        updateIfNotNull(command.reqIfTypeCd) { reqIfTypeCd = it }
        updateIfNotNull(command.excelReqProcCd) { excelReqProcCd = it }
        updateIfNotNull(command.atchFileGrupId) { atchFileGrupId = it }
        updateIfNotNull(command.reqPossTstLimitYn) { reqPossTstLimitYn = it }
        // 담당자 정보
        updateIfNotNull(command.gcAcctPicId) { gcAcctPicId = it }
        updateIfNotNull(command.gcAcctPicNm) { gcAcctPicNm = it }
        updateIfNotNull(command.gcAcctPicTelno) { gcAcctPicTelno = it }

        // 공통
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    /**
     * command의 non-null 필드가 현재 값과 다른지 검사 (updateCust 미러링)
     * 변경사항이 없으면 false → UPDATE/이력 INSERT skip 용도
     */
    fun hasChanges(command: CustUpdateCommand): Boolean {
        fun <T> changed(commandVal: T?, currentVal: T?): Boolean =
            commandVal != null && commandVal != currentVal

        // 기본정보
        if (changed(command.custCd, custCd)) return true
        if (changed(command.custNm, custNm)) return true
        if (changed(command.custDivCd, custDivCd)) return true
        if (changed(command.directAcctCd, directAcctCd)) return true
        if (changed(command.directAcctAcctCd, directAcctAcctCd)) return true
        if (changed(command.rprsNm, rprsNm)) return true
        if (changed(command.rstOutputCustNm, rstOutputCustNm)) return true
        if (changed(command.careInstId, careInstId)) return true
        if (changed(command.custTypeCd, custTypeCd)) return true
        if (changed(command.bzoffiCd, bzoffiCd)) return true
        if (changed(command.bzoffiPicId, bzoffiPicId)) return true
        if (changed(command.custStatCd, custStatCd)) return true
        if (changed(command.reqPossYn, reqPossYn)) return true
        if (changed(command.rprsCustYn, rprsCustYn)) return true
        if (changed(command.rprsCustCd, rprsCustCd)) return true
        if (changed(command.studyProjCustYn, studyProjCustYn)) return true
        if (changed(command.studyProjNm, studyProjNm)) return true
        // 기관/연락처
        if (changed(command.asrtCd, asrtCd)) return true
        if (changed(command.careInstNo, careInstNo)) return true
        if (changed(command.telNo, telNo)) return true
        if (changed(command.faxNo, faxNo)) return true
        if (changed(command.zipcd, zipcd)) return true
        if (changed(command.addr1, addr1)) return true
        if (changed(command.addr2, addr2)) return true
        if (changed(command.reqDivCd, reqDivCd)) return true
        // 사업자등록정보
        if (changed(command.bizrno, bizrno)) return true
        if (changed(command.sapCustCd, sapCustCd)) return true
        if (changed(command.corpNo, corpNo)) return true
        if (changed(command.biznm, biznm)) return true
        if (changed(command.bztp, bztp)) return true
        if (changed(command.bzse, bzse)) return true
        if (changed(command.bizregRprsNm, bizregRprsNm)) return true
        if (changed(command.openDt, openDt)) return true
        // 수금/정산/계산서
        if (changed(command.billPublYn, billPublYn)) return true
        if (changed(command.addtaxInclYn, addtaxInclYn)) return true
        if (changed(command.billPic, billPic)) return true
        if (changed(command.billPicEmaiAddr, billPicEmaiAddr)) return true
        if (changed(command.billPicTelno, billPicTelno)) return true
        if (changed(command.billPublDt, billPublDt)) return true
        if (changed(command.payRtday, payRtday)) return true
        if (changed(command.payPlanDt, payPlanDt)) return true
        if (changed(command.payMethodCd, payMethodCd)) return true
        if (changed(command.billAutoPublTargetYn, billAutoPublTargetYn)) return true
        if (changed(command.gccStmtMethodCd, gccStmtMethodCd)) return true
        if (changed(command.spcmPickupMethodCd, spcmPickupMethodCd)) return true
        if (changed(command.gcgPickupPicEmpNo, gcgPickupPicEmpNo)) return true
        if (changed(command.outamtWritingYn, outamtWritingYn)) return true
        // 해외거래처
        if (changed(command.frgnAcctYn, frgnAcctYn)) return true
        if (changed(command.natnCd, natnCd)) return true
        if (changed(command.useLangCd, useLangCd)) return true
        if (changed(command.crcyCd, crcyCd)) return true
        // 기타
        if (changed(command.custGradeCd, custGradeCd)) return true
        if (changed(command.branchCd, branchCd)) return true
        if (changed(command.hpUrl, hpUrl)) return true
        if (changed(command.taxDivCd, taxDivCd)) return true
        if (changed(command.rprsAcctBillCombPublYn, rprsAcctBillCombPublYn)) return true
        if (changed(command.truncUnitCd, truncUnitCd)) return true
        if (changed(command.invcEmailRecpYn, invcEmailRecpYn)) return true
        if (changed(command.invcRecpEmailAddr, invcRecpEmailAddr)) return true
        if (changed(command.sotOutputYn, sotOutputYn)) return true
        if (changed(command.sotOutputQnty, sotOutputQnty)) return true
        if (changed(command.rstNtcnRecpYn, rstNtcnRecpYn)) return true
        if (changed(command.rstNtcnRecpEmailAddr, rstNtcnRecpEmailAddr)) return true
        if (changed(command.reqMethodCd, reqMethodCd)) return true
        if (changed(command.reqIfTypeCd, reqIfTypeCd)) return true
        if (changed(command.excelReqProcCd, excelReqProcCd)) return true
        if (changed(command.atchFileGrupId, atchFileGrupId)) return true
        if (changed(command.reqPossTstLimitYn, reqPossTstLimitYn)) return true
        // 담당자 정보
        if (changed(command.gcAcctPicId, gcAcctPicId)) return true
        if (changed(command.gcAcctPicNm, gcAcctPicNm)) return true
        if (changed(command.gcAcctPicTelno, gcAcctPicTelno)) return true

        return false
    }

    private fun <T> updateIfNotNull(value: T?, setter: (T) -> Unit) {
        value?.let(setter)
    }
}
