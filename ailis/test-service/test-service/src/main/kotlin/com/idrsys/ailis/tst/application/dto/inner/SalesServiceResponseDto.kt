package com.idrsys.ailis.tst.application.dto.inner

data class CustCdNmResponse(
  val custMstId: String?,
  val custCd: String?,
  val custNm: String?
)

/**
 * 고객코드/명 검색(LIKE) 결과 - 후보 코드 목록 조회용
 */
data class CustCdSearchResponse(
  val custCd: String?
)
