package com.idrsys.ailis.req.shared.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 리샘플 재의뢰(B)가 원 의뢰(A)를 가리키는 규약.
 *
 * B의 참조항목 TA0093(1차접수번호)에 A의 15자리 접수번호(yyyyMMdd + 7자리 의뢰번호)를 담는다.
 * - LIMS 전송(data-coll-service)이 이 값을 resample_origin 으로 내려보내고,
 * - BO/FO 결과 목록이 이 값의 존재로 "재의뢰 완료"를 파생하므로(tst-service·fo-tst-service의
 *   buildResampleOrderedYnField), 형식이 어긋나면 화면 버튼과 LIMS 연동이 모두 깨진다.
 * 형식은 LIMS 콜백 경로의 tstReqDtNo(TstReqDtNoParser)와 동일하다.
 */
object ResampleOrigin {
    /** 참조항목 코드: 1차접수번호 */
    const val REF_CD = "TA0093"

    /** A의 15자리 접수번호 문자열. 예: 2026-09-03 / 1715068 → "202609031715068" */
    fun key(tstReqDt: LocalDate, tstReqNo: Long): String =
        tstReqDt.format(DateTimeFormatter.BASIC_ISO_DATE) + "%07d".format(tstReqNo)
}
