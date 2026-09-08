package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TstItemListResponse(
    val tstItemId: String,
    val reqDivCd: String?,              // 구분 (rbs_tst_item.tst_req_div_cd)
    val reqStatCd: String?,             // 단계 코드 (rbs_tst_item.tst_req_stat_cd)
    val reqStatNm: String?,             // 단계명 (service layer에서 치환)
    val tstReqDt: String,               // 등록일자 (rbs_tst_item.tst_req_dt)
    val tstReqNo: Long,                 // 등록번호 (rbs_tst_item.tst_req_no)
    val genomeRegNo: String? = null,    // 타기관등록번호 (yyyymmdd-영업소코드-seq)
    val custCd: String,                 // 거래처코드 (rbs_patient.cust_cd) - 재수탁
    val custNm: String?,                // 재수탁거래처 (scs_cust_mst.cust_nm)
    val directAcctCd: String,           // 거래처코드 기준 (rbs_patient.direct_acct_cd)
    val directAcctNm: String?,          // 거래처명 (scs_cust_mst.direct_acct_nm)
    val patNm: String,                  // 수진자명 (rbs_patient.pat_nm)
    val patAge: Int?,                   // 나이 (rbs_patient.pat_age)
    val patGenderCd: String?,           // 성별 (rbs_patient.pat_gender_cd)
    val patBday: String?,               // 생년월일 (rbs_patient.pat_bday)
    val hospChartNo: String?,           // 차트번호 (rbs_patient.hosp_chart_no)
    val spcmCd: String?,                // 검체코드 (rbs_tst_item.spcm_cd)
    val spcmNm: String?,                // 검체명 (bbs_spcm.spcm_nm)
    val tstCd: String,                  // 검사코드 (rbs_tst_item.tst_cd)
    val tstNm: String,                  // 검사항목명 (bts_item.tst_nm)
    val mediSbjtNm: String?,            // 진료과명 (rbs_patient.medi_sbjt_nm)
    val memo: String?,                  // 기타메모 (rbs_patient.memo)
    val stndPrice: Int,                 // 기준수가 (rbs_tst_item.stnd_price)
    val demandCharge: Int,              // 청구수가 (rbs_tst_item.demand_charge)
    val supval: Int,                    // 공급가액 (rbs_tst_item.supval)
    val addtax: Int,                    // 부가세 (rbs_tst_item.addtax)
    val changedPrice: Int?,             // 변경수가 (rbs_amt_chg.after_change_price)
    val chargeChangeCd: String?,        // 변경사유 (rbs_tst_item.charge_change_cd)
    val insuCd: String?,                // 보험코드 (bts_item.insu_cd)
    val relTstReqNo: Long?,             // 관련의뢰번호 (추후 추가)
    val relTstReqDt: String?,           // 관련의뢰일자 (추후 추가)
    val apprStep: String?,              // 승인단계 (rbs_amt_chg.appr_lvl_cd)
    val apprDtime: String?,             // 승인일자 (승인 테이블 필요)
    val apprStatCd: String?,            // 승인상태 (rbs_amt_chg.last_appr_stat_cd)
    val creator: String?,               // 등록자
    val createDtime: LocalDateTime?,    // 오더등록일시 (rbs_tst_item.create_dtime)
    val tstTatDt: LocalDate?,           // 결과보고예정일 (rbs_tst_item.tst_tat_dt)
    val agmtRegYn: Boolean,             // 동의서 (rbs_patient.agmt_reg_yn)
    val reqRegYn: Boolean,              // 의뢰서 (rbs_patient.req_reg_yn)
    val limsRcvDtime: LocalDateTime?,   // 검사종료일 (tbs_tst_report.lims_rcv_dtime)
    val limsTatDt: LocalDate?,          // 지놈예정일 (rbs_tst_item.lims_tat_dt)
    val awbNo: String? = null,          // 운송번호 (rbs_tst_item.awb_no)
    val awbComNm: String? = null,       // 운송사명 (FDCD 코드 치환값)
)

data class TstItemRetstResponse(
    val processedCount: Int,
    val skippedTstCds: List<String>
)