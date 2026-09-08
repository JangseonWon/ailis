package com.idrsys.ailis.datacoll.domain.model.lims

/**
 * LIMS 전송 시 리샘플(재채취) 여부와 원 의뢰번호를 참조항목에서 결정한다.
 *
 * 규칙
 * - 리샘플 의뢰는 참조항목 TA0093(1차접수번호)에 원 의뢰번호를 갖는다.
 * - GCLabs 경유 의뢰는 ex-gateway가 같은 의미를 TA0095(기존의뢰번호)에 넣으므로 폴백으로 본다.
 * - 값이 비어 있는 행은 "없는 것"으로 본다. 행의 존재가 아니라 값의 존재가 리샘플의 근거다.
 *
 * 케이스별 판정
 * - 두 코드 모두 행이 없다                      → 일반 의뢰 (null)
 * - TA0093에 값이 있다                          → 리샘플, 원 의뢰 = TA0093 값 (TA0095가 있어도 TA0093 우선)
 * - TA0093이 없거나 빈 값이고 TA0095에 값이 있다 → 리샘플, 원 의뢰 = TA0095 값
 * - 행은 있지만 값이 모두 빈 문자열/공백이다      → 일반 의뢰 (null)
 *
 * 마지막 케이스가 이 함수를 만든 이유다. NIPT 계열 검사는 등록 화면에 TA0093 입력칸이 뜨고,
 * 일반 의뢰에서는 당연히 비워 두는데 저장 서버가 빈 값 행을 걸러내지 않아 rbs_ref_item에 남는다.
 * 행 존재만으로 판정하면 이런 일반 의뢰가 LIMS에 resample=true, resample_origin=null로 나간다.
 *
 * resample 플래그와 resample_origin을 이 함수의 반환값 하나에서 파생시키므로 두 값이 어긋날 수 없다.
 */
object LimsResampleOrigin {

    /** 우선순위 순서. 앞의 코드에 값이 있으면 뒤는 보지 않는다. */
    private val ORIGIN_REF_CDS = listOf("TA0093", "TA0095")

    /**
     * @return 원 의뢰번호(리샘플 의뢰), 리샘플이 아니면 null
     */
    fun resolve(refItems: List<RefItemDto>): String? =
        ORIGIN_REF_CDS.firstNotNullOfOrNull { refCd ->
            refItems.firstOrNull { it.refCd == refCd && !it.refCont.isNullOrBlank() }?.refCont
        }
}
