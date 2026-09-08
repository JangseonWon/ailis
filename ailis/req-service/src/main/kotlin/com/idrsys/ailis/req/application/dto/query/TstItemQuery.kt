package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class TatInfo(
    val tstTatday: Int,
    val tstDayweek: String,   // 7-char, index 0=월(Mon) ... 6=일(Sun)
)

data class TstItemInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String,          // bts_item.tst_nm
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val spcmCd: String?,
    val spcmNm: String?,        // bbs_spcm.spcm_nm
    val emerYn: Boolean,
    val retstNum: Int,
    val tstStat1Cd: String,
    val tstStat2Cd: String,
    val tstRstTypeId: String,
    val insurePrice: BigDecimal,
    val stndPrice: BigDecimal,
    val crcyCd: String,
    val demandCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val demandPriceUpdateYn: Boolean,
    val demandPriceUpdateDtime: LocalDateTime?,
    val closingCd: String?,
    val closingDtime: LocalDateTime?,
    val exrtId: Long?,
    val closingDemandCharge: BigDecimal?,
    val closingSupval: BigDecimal?,
    val closingAddtax: BigDecimal?,
    val chargeChangeCd: String?,
    val closingMemo: String?,
    val closingUser: String?,
    val awbNo: String?,
    val awbCom: String?,
    val limsApplyCd: String,
    val limsApplyDtime: LocalDateTime?,
    val tstTatDt: LocalDate? = null,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class TstItemDeleteInfo(
    val tstCd: String,
    val spcmCd: String
)

data class TstItemListInfo(
    val tstItemId: String,
    val reqDivCd: String?,              // 구분 (rbs_tst_item.tst_req_div_cd)
    val reqStatCd: String?,             // 단계 코드 (rbs_tst_item.tst_req_stat_cd)
    val reqStatNm: String?,             // 단계명 (service layer에서 치환)
    val tstReqDt: LocalDate,            // 의뢰일자 (rbs_tst_item.tst_req_dt)
    val tstReqNo: Long,                 // 의뢰번호 (rbs_tst_item.tst_req_no)
    val custCd: String,                 // 고객코드 (rbs_patient.cust_cd)
    val custNm: String?,                // 고객명 (scs_cust_mst.cust_nm) inner
    val directAcctCd: String,           // 직접거래처 (rbs_patient.direct_acct_cd)
    val directAcctBar: String? = null,  // 직접거래처 바코드 (rbs_patient.direct_acct_bar)
    val directAcctNm: String?,          // 직접거래처명 (scs_cust_mst.cust_nm) inner
    val patNm: String,                  // 수진자 (rbs_patient.pat_nm)
    val patBday: LocalDate?,            // 생년월일 (rbs_patient.pat_bday)
    val hospChartNo: String?,           // 차트번호 (rbs_patient.hosp_chart_no)
    val spcmCd: String?,                // 검체코드 (rbs_tst_item.spcm_cd)
    val spcmNm: String?,                // 검체명 (bbs_spcm.spcm_nm)
    val tstCd: String,                  // 검사코드 (rbs_tst_item.tst_cd)
    val tstNm: String,                  // 검사명 (bts_item.tst_nm)
    val stndPrice: Int,                 // 기준수가 (rbs_tst_item.stnd_price)
    val demandCharge: Int,              // 청구수가 (rbs_tst_item.demand_charge)
    val supval: Int,                    // 공급가액 (rbs_tst_item.supval)
    val addtax: Int,                    // 부가세 (rbs_tst_item.addtax)
    val changedPrice: Int?,             // 변경수가 (rbs_amt_chg.after_change_price)
    val chargeChangeCd: String?,        // 변경사유 (rbs_tst_item.charge_change_cd)
    val memo: String?,                  // 메모 (rbs_patient.memo)
    val relTstReqNo: Long?,             // 관련의뢰번호 (추후 추가)
    val relTstReqDt: LocalDate?,        // 관련의뢰일자 (추후 추가)
    val apprStep: String?,              // 승인단계 (rbs_amt_chg.appr_lvl_cd)
    val apprDtime: LocalDateTime?,      // 승인일자 (승인 테이블 필요)
    val apprStatCd: String?,            // 승인상태 (rbs_amt_chg.last_appr_stat_cd)
    val creator: String?,               // 등록자 (rbs_amt_chg.creator) - nullable for LEFT OUTER JOIN
    val createDtime: LocalDateTime?,    // 등록일시 (rbs_amt_chg.create_dtime) - nullable for LEFT OUTER JOIN
    val patAge: Int? = null,            // 나이 (rbs_patient.pat_age)
    val patGenderCd: String? = null,    // 성별 (rbs_patient.pat_gender_cd)
    val mediSbjtNm: String? = null,     // 진료과명 (rbs_patient.medi_sbjt_nm)
    val insuCd: String? = null,         // 보험코드 (bts_item.insu_cd)
    val tstTatDt: LocalDate? = null,    // 결과보고예정일 (rbs_tst_item.tst_tat_dt)
    val agmtRegYn: Boolean = false,     // 동의서 (rbs_patient.agmt_reg_yn)
    val reqRegYn: Boolean = false,      // 의뢰서 (rbs_patient.req_reg_yn)
    val limsRcvDtime: LocalDateTime? = null, // 검사종료일 (tbs_tst_report.lims_rcv_dtime)
    val limsTatDt: LocalDate? = null,   // 지놈예정일 (rbs_tst_item.lims_tat_dt)
    val awbNo: String? = null,          // 운송번호 (rbs_tst_item.awb_no)
    val awbCom: String? = null,         // 운송사 코드 (rbs_tst_item.awb_com)
    val awbComNm: String? = null,       // 운송사명 (service layer에서 FDCD 코드로 치환)
)

/**
 * Combined TstItem + Patient info for building RequestResponse.
 * Used by ExternalRequestTempService when querying from rbs_tst_item + rbs_patient + bts_item.
 */
data class TstItemWithPatientInfo(
    // rbs_tst_item
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String,            // bts_item
    val createDtime: LocalDateTime,
    // rbs_patient
    val custCd: String,
    val directAcctCd: String,
    val patNm: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val memo: String?,
    val spcmTakeDt: LocalDate?,
    val spcmCnt: Int?,
)

/**
 * LIMS 전송 대상 검사항목 정보 (rbs_tst_item + rbs_patient + bbs_spcm + bts_item JOIN)
 * lims_apply_cd = 'LACD_DRAFT' 인 미전송 항목을 배치로 전송할 때 사용
 */
data class LimsDraftItemInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,                  // = service
    val tstReqStatCd: String?,          // 의뢰상태 (RQST_S: 접수, RQST_C: 취소) → cancel 필드 매핑
    val limsTatDt: LocalDate?,          // = date_due
    val tstNm: String?,                 // bts_item.tst_nm = service_name
    val spcmNm: String?,                // bbs_spcm.spcm_nm = sample_type
    val custCd: String,                 // = customer_code
    val directAcctCd: String?,          // rbs_patient.direct_acct_cd (직접거래처코드)
    val directAcctBar: String?,         // rbs_patient.direct_acct_bar (G010000 바코드용)
    val patNm: String?,                 // = patient_name
    val patGenderCd: String?,           // = sex (GD_M→M, GD_FM→F)
    val patBday: LocalDate?,            // = birth
    val patAge: Int?,                   // = age
    val hospChartNo: String?,           // = mrn
    val mediSbjtNm: String?,            // = customer_dept_name
    val drNm: String?,                  // = physician
    val sikRoom: String?,               // = ward
    val spcmTakeDt: LocalDate?,         // = date_sampling
    val remark: String?,                // = remark
    val memo: String?,                  // = info
    val refItems: List<RefItemSimpleInfo>  // = request_info (TA0093 포함)
)

/**
 * rbs_ref_item 의 참조항목 단순 DTO
 */
data class RefItemSimpleInfo(
    val refCd: String,
    val refCont: String?
)

/**
 * LIMS 적용 코드 벌크 업데이트용 DTO
 */
data class LimsApplyUpdate(
    val tstItemId: String,
    val limsApplyCd: String
)

/**
 * Internal DTO for StandardCharge data from BTS_STND_CHARGE.
 * TstItemCustomRepositoryImpl에서 수가 정보 select - insert 할 때 사용.
 */
internal data class StandardChargeInfo(
    val tstCd: String,
    val stndPrice: BigDecimal,
    val insurePrice: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

/**
 * Internal DTO for CustomerCharge data from SCS_CUST_CHARGE (via sales-service).
 * TstItemCustomRepositoryImpl에서 고객 수가 정보 조회 시 사용.
 */
internal data class CustomerChargeInfo(
    val custCd: String,
    val tstCd: String,
    val crcyCd: String,
    val specialCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)

/**
 * 수가 재계산 후보 항목 정보.
 * rbs_tst_item + rbs_patient + bts_item JOIN 결과.
 */
data class ChargeMismatchCandidateInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String,
    val custCd: String,
    val demandCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)
