package com.idrsys.ailis.fobase.shared.constant

/**
 * FO 공지사항 대상(cco_noti_target.noti_target_cd) 매칭 코드.
 * base_scm 시스템코드 카테고리 'NTSCP'에 등록된 값과 일치해야 한다.
 */
object NoticeTargetCode {
    const val DOMESTIC_MEMBER = "FO_DOM_MEM"
    const val DOMESTIC_GUEST = "FO_DOM_GUEST"
    const val FOREIGN_MEMBER = "FO_FRGN_MEM"
    const val FOREIGN_GUEST = "FO_FRGN_GUEST"

    /**
     * 로그인 상태(및 국내/해외)에 따라 노출 가능한 대상코드 목록을 반환한다.
     * 게스트 대상 공지는 회원에게도 보여야 하므로(비대칭 관계), 로그인 시 회원 코드 + 같은 지역 게스트 코드를
     * 함께 반환한다. 반대로 회원 전용 공지는 게스트에게 보이면 안 되므로 비로그인 시엔 게스트 코드만 반환한다.
     */
    fun resolve(frgnAcctYn: Boolean, isLoggedIn: Boolean): List<String> = when {
        isLoggedIn && frgnAcctYn -> listOf(FOREIGN_MEMBER, FOREIGN_GUEST)
        isLoggedIn -> listOf(DOMESTIC_MEMBER, DOMESTIC_GUEST)
        frgnAcctYn -> listOf(FOREIGN_GUEST)
        else -> listOf(DOMESTIC_GUEST)
    }
}
