package com.idrsys.ailis.req.application.dto.request.linkInfo

import java.time.LocalDate

data class ExternalRequestSearchParam(
    val startTstReqDt: String? = null,  // 전송일자 시작
    val endTstReqDt: String? = null,    // 전송일자 종료
    val isRegistered: Boolean? = null,
    val custCd: String? = null,
    val custNm: String? = null,
    val directAcctCd: String? = null,
    val rgstCd: String? = null,
)

data class ApiRequestSearchParam(
    // 필수 항목
    val requestDataFrom: LocalDate, // 의뢰일 검색 시작
    val requestDataTo: LocalDate,   // 의뢰일 검색 종료

    // 선택 항목
    val sample: SampleSearch? = null,
    val service: ServiceSearch? = null,
    val organization: OrganizationSearch? = null,
    val patient: PatientSearch? = null,

    // 웹 검색 조건
    val custCd: String? = null,
    val custNm: String? = null,
    val rgstCd: String? = null,
)

data class SampleSearch(
    val serial: String? = null // 의료재단 검체 식별자
)

data class ServiceSearch(
    val serial: String? = null // 의료재단 검사 식별자
)

data class OrganizationSearch(
    val serial: String? = null // 의료재단 기관 식별자
)

data class PatientSearch(
    val serial: String? = null, // 거래처 수진자 식별자
    val name: String? = null    // 수진자명
)

