package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * rbs_tst_doc 조회 결과.
 *
 * S3 접근에 필요한 좌표(bucketNm / objKey / objVerId)를 포함하므로
 * 외부로 그대로 내보내지 않는다. 응답 DTO 로 변환할 때 좌표는 제거한다.
 */
data class TstDocInfo(
    val tstDocId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String?,
    val docDivCd: String,
    val docSeq: Int,
    val bucketNm: String,
    val objKey: String,
    val objVerId: String?,
    val orgFileNm: String?,
    val fileExt: String?,
    val fileSize: Long?,
    val mimeTypeCd: String?,
    val mapUser: String?,
    val mapDtime: LocalDateTime?,
    val createDtime: LocalDateTime
)
