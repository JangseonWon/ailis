package com.idrsys.ailis.datacoll.domain.model.exrt

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 한국수출입은행 API 응답 DTO
 * API 예시: GET https://oapi.koreaexim.go.kr/site/program/financial/exchangeJSON
 *           ?authkey={key}&data=AP01&searchdate=20251124
 */

/**
 * 환율 정보 (API 직접 배열 반환)
 *
 * @property result 결과 코드 (1=성공, 기타=실패)
 * @property curUnit 통화코드 (USD, JPY, EUR 등)
 * @property curNm 통화명
 * @property ttb 전신환(송금) 받으실 때
 * @property tts 전신환(송금) 보내실 때
 * @property dealBasR 매매 기준율 ⭐ (콤마 포함 문자열, 예: "1,430.50")
 * @property bkpr 장부가격
 * @property yyEfeeR 년환가료율
 * @property tenDdEfeeR 10일환가료율
 * @property kftcDealBasR 서울외국환중개 매매기준율
 * @property kftcBkpr 서울외국환중개 장부가격
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class ExrtInfo(
    @JsonProperty("result")
    val result: Int,

    @JsonProperty("cur_unit")
    val curUnit: String,

    @JsonProperty("cur_nm")
    val curNm: String?,

    @JsonProperty("ttb")
    val ttb: String?,

    @JsonProperty("tts")
    val tts: String?,

    @JsonProperty("deal_bas_r")
    val dealBasR: String,  // ⭐ 기준 환율 (콤마 포함)

    @JsonProperty("bkpr")
    val bkpr: String?,

    @JsonProperty("yy_efee_r")
    val yyEfeeR: String?,

    @JsonProperty("ten_dd_efee_r")
    val tenDdEfeeR: String?,

    @JsonProperty("kftc_deal_bas_r")
    val kftcDealBasR: String?,

    @JsonProperty("kftc_bkpr")
    val kftcBkpr: String?
)
