package com.idrsys.ailis.req.domain.enums

/**
 * 검사의뢰 제출서류 구분.
 *
 * 코드값은 시스템코드 그룹 `TST_REQ_DOC` 와 동일하며, 기존 `csy_atch_file.add_info_cd` 에서
 * 쓰던 값을 그대로 재사용한다. 화면의 시스템코드 치환도 같은 그룹을 쓴다.
 *
 * 통합문서를 별도 상수로 두는 이유
 *   S3 실측 결과 `..._통합문서_1.pdf` 형태의 의뢰서+동의서 합본이 실제로 존재한다.
 *   이 건은 의뢰서 등록여부와 동의서 등록여부를 **둘 다 Y** 로 만들어야 한다.
 *   이 규칙을 화면·쿼리마다 흩어놓으면 반드시 한 곳에서 빠지므로 여기 한 곳에 모은다.
 */
enum class TstDocDivision(
    val code: String,
    val label: String,
    /** 이 구분이 "의뢰서 등록됨" 판정에 포함되는가 */
    val countsAsRequestForm: Boolean,
    /** 이 구분이 "동의서 등록됨" 판정에 포함되는가 */
    val countsAsConsentForm: Boolean
) {
    /** 동의서 */
    AGREEMENT("TST_REQ_DOC_10", "동의서", false, true),

    /** 의뢰서 + 동의서 합본 */
    COMBINED("TST_REQ_DOC_12", "통합문서", true, true),

    /** 의뢰서 */
    REQUEST("TST_REQ_DOC_20", "의뢰서", true, false);

    companion object {

        fun fromCode(code: String?): TstDocDivision? =
            entries.firstOrNull { it.code == code }

        fun labelOf(code: String?): String? =
            fromCode(code)?.label

        /** "의뢰서 등록됨" 판정에 쓰는 코드 목록 (의뢰서 + 통합문서) */
        val requestFormCodes: List<String> =
            entries.filter { it.countsAsRequestForm }.map { it.code }

        /** "동의서 등록됨" 판정에 쓰는 코드 목록 (동의서 + 통합문서) */
        val consentFormCodes: List<String> =
            entries.filter { it.countsAsConsentForm }.map { it.code }

        /**
         * S3 파일명에 쓰이는 한글 문서종류를 코드로 변환한다.
         *
         * LIMS 가 payload 로 코드를 주는 것이 정상 경로이지만,
         * 초기 적재를 S3 키 파싱으로 처리할 때를 위해 남겨둔다.
         */
        fun fromFileNameToken(token: String?): TstDocDivision? =
            entries.firstOrNull { it.label == token }
    }
}
