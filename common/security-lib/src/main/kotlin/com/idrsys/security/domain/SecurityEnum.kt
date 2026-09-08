package com.idrsys.security.domain

enum class LoginErrCode(val code: String, val msg: String) {
    INVALID_ID_ERR("INVALID_ID_ERR", "아이디가 존재하지않습니다.\n확인 후 다시 입력해주세요."),
    IPADDR_ERR("IPADDR_ERR", "지정된 IP 주소와 맞지 않습니다.\nIP주소가 변경되었다면 관리자 확인 후 로그인 해주세요."),
    PWD_EXCEED_LIMIT("PWD_EXCEED_LIMIT", "비밀번호 오류 5회 초과로 잠금 처리되었습니다.\n휴대폰 인증 후 비밀번호를 재설정 해주세요."),
    ID_PWD_FAIL("ID_PWD_FAIL", "비밀번호 오류입니다.\n오류 횟수 초과시 계정 잠금 처리됩니다.(%d회 / %d회)"),
    WAIT_STAT_ERR("WAIT_STAT_ERR", "승인처리가 완료되지 않았습니다.\n승인이 완료 된 후 로그인 하실 수 있습니다."),
    CANCEL_STAT_ERR("CANCEL_STAT_ERR", "승인이 반려되었습니다. 관리자에게 문의해 주시기 바랍니다."),
    NO_USE_ERR("NO_USE_ERR", "해당소속으로 접속이 불가합니다."),
    DORMANT_ACCNT_ERR("DORMANT_ACCNT_ERR", "6개월이상 로그인 이력이 없어 휴면처리 되었습니다. 로그인하시려면 관리자에게 문의 해 주세요."),
    ENTR_MTHD_ERR_EMAIL_MEM("ENTR_MTHD_ERR_EMAIL_MEM", "이메일로 가입하셨어요.\n이메일 주소와 비밀번호로 로그인해주세요."),
    ENTR_MTHD_ERR_KAKAO_MEM("ENTR_MTHD_ERR_KAKAO_MEM", "Kakao로 가입하셨어요.\nKakao 소셜 로그인을 이용해주세요."),
    ENTR_MTHD_ERR_NAVER_MEM("ENTR_MTHD_ERR_NAVER_MEM", "Naver로 가입하셨어요.\nNaver 소셜 로그인을 이용해주세요."),
    NO_SOCIAL_USER_ERR("NO_SOCIAL_USER_ERR", "해당 계정으로 가입된 정보가 없습니다.\n신규 가입 하시겠어요?\n"),
    NO_MATCHED_COMPANY_ERR("NO_MATCHED_COMPANY_ERR", "해당 계정으로 가입된 정보가 없습니다.\n신규 가입 하시겠어요?"),
    CANCELLATION_USER_ERR(
        "CANCELLATION_USER_ERR",
        "탈퇴를 진행하신 계정입니다.\n본인인증 후 1:1 문의를 통해 복구를 진행하시겠습니까?"
    )
}

enum class LinkSectCd(private val codeName: String) {
    KAKAO("카카오"),
    NAVER("네이버"),
    GOOGLE("구글")
    ;

    fun getCodeName(): String = this.codeName
}

/** 관리자계정상태코드 ADMIN_ACCT_STAT_CD **/
enum class AdminAcctStatCd(private val codeName: String) {
    WAITING("대기"),
    APPROVE("승인"),
    REQUEST("승인요청"),
    REJECT("반려"),
    NORMAL("정상"),
    LOCK("잠김"),
    DORMANCY("휴면"),
    CANCELLATION("탈퇴"),
    DENY("접속불가")
    ;

    fun getCodeName(): String = this.codeName
}

/** 가입방법 ENTR_MTHD_CD **/
enum class EntrMthdCd(private val codeName: String) {
    KAKAO("카카오"),
    NAVER("네이버"),
    GOOGLE("구글"),
    EMAIL("EMAIL"),
    VIRTUAL("가상")
    ;

    fun getCodeName(): String = this.codeName
}
