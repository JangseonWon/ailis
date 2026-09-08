package com.idrsys.ailis.req.application.dto.response

import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import java.time.LocalDate
import java.time.LocalDateTime

// 접수검사의뢰 조회
data class TstRequestDetailResponse(
    // 수진자
    val patientId: String,              // UUID
    val tstReqDt: LocalDate,            // 의뢰일자: req_scm.rbs_patient.tst_req_dt
    val tstReqNo: Long,                 // 의뢰번호: req_scm.rbs_patient.tst_req_no
    val patNm: String?,                 // 수진자명: req_scm.rbs_patient.pat_nm
    val hospChartNo: String?,           // 차트번호: req_scm.rbs_patient.hosp_chart_no
    val patRrn1: String?,               // 주민번호 앞자리: req_scm.rbs_patient.pat_rrn1
    val patBday: LocalDate?,            // 생년월일: req_scm.rbs_patient.pat_bday
    val patAge: Int?,                   // 나이: req_scm.rbs_patient.pat_age
    val patGenderCd: String?,           // 성별: req_scm.rbs_patient.pat_gender_cd
    val mediSbjtNm: String?,            // 진료과목: req_scm.rbs_patient.medi_sbjt_nm
    val sikRoom: String?,               // 병동: req_scm.rbs_patient.sik_room
    val drNm: String?,                  // 담당의사: req_scm.rbs_patient.dr_nm
    val spcmTakeDt: LocalDate?,         // 검체채취일시: req_scm.rbs_patient.spcm_take_dt
    val spcmCnt: Int?,                  // 검체수: req_scm.rbs_patient.spcm_cnt
    val memo: String?,                  // 접수메모: req_scm.rbs_patient.memo
    val tstReqDivCd: String?,           // 의뢰구분: req_scm.rbs_patient.tst_req_div_cd(RQDV)
    val tstReqStatCd: String?,          // 의뢰상태: req_scm.rbs_patient.tst_req_stat_cd(RQST)
    val reportLanCd: String,            // 결과지 타입(국문/영문): req_scm.rbs_patient.report_lan_cd
    val directAcctCd: String,           // 직접거래처
    val custCd: String,                 // 고객코드
    val atchFileGrupId: String?,        // 첨부파일 그룹 ID
    // (inner 조건: req_scm.rbs_patient.cust_cd = sales_scm.scs_cust_mst.cust_cd)
    val telNo: String?,                 // 고객전화: sales_scm.scs_cust_mst.tel_no
    val custNm: String?,                // 고객명: sales_scm.scs_cust_mst.cust_nm
    val branchCd: String?,              // 지점코드: sales_scm.scs_cust_mst.branch_cd
    val bzoffiCd: String?,              // 영업소코드: sales_scm.scs_cust_mst.bzoffi_cd
    // 영업담당자 목록 (1:N)
    // (inner 조건: req_scm.rbs_patient.cust_cd = sales_scm.scs_cust_mst.cust_cd)
    // 기준: sales_scm.scs_cust_mst.cust_cd = sales_scm.scs_gcgn_sals_pic_info.cust_cd
    //       base_scm.cco_user.user_id = sales_scm.scs_gcgn_sals_pic_info.emp_user_id
    val salsPics: List<SalesPicResponse>?, // inner response
    // 검사항목 목록 (1:N)
    // 조인:
    //   req_scm.rbs_patient.tst_req_dt = req_scm.rbs_tst_item.tst_req_dt
    //   req_scm.rbs_patient.tst_req_no = req_scm.rbs_tst_item.tst_req_no
    val tstItems: List<TstItemResponse>?,
    // 참조항목 목록 (1:N)
    // 조인:
    //   req_scm.rbs_patient.tst_req_dt = req_scm.rbs_ref_item.tst_req_dt
    //   req_scm.rbs_patient.tst_req_no = req_scm.rbs_ref_item.tst_req_no
    val refItems: List<RefItemResponse>?
)


data class TstItemResponse(
    val tstCd: String,              // 검사코드: tst_scm.rbs_tst_item.tst_cd
    val tstNm: String,              // 검사명: tst_scm.bts_item.tst_nm        inner join
    val spcmCd: String?,             // 검체코드: tst_scm.rbs_tst_item.spcm_cd
    val spcmNm: String?,             // 검체명: tst_scm.bbs_spcm.spcm_nm
    val awbNo: String?,
    val awbCom: String?,
    val creator: String,            // 등록자: tst_scm.rbs_tst_item.creator
    val createDtime: LocalDateTime // 등록일시: tst_scm.rbs_tst_item.create_dtime
)

data class RefItemResponse(
    val refItemId: String,
    val refCd: String,              // 참조항목 코드: tst_scm.rbs_ref_item.ref_cd
    val refNm: String,              // 참조항목명: tst_scm.bbs_tst_ref.ref_nm    inner join
    val refCont: String,            // 참조내용: tst_scm.rbs_ref_item.ref_cont
    val creator: String,
    val createDtime: String,
    val updater: String,
    val updateDtime: String
)

// 접수검사의뢰 저장 응답 (간소화된 응답)
data class TstRequestSaveResponse(
    val patientId: String,      // 수진자 ID
    val tstReqDt: LocalDate,    // 의뢰일자
    val tstReqNo: Long          // 의뢰번호
)