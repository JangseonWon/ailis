package com.idrsys.ailis.bogateway.domain.enums


enum class LoginErrCode(val code: String, val msg: String) {
    ID_PWD_MISSING("ID_PWD_MISSING", "ID, 비밀번호를 입력해주세요."),
    BLOCK_STAT_ERR("BLOCK_STAT_ERR", "계정이 차단되었습니다. 관리자에게 문의해 주시기 바랍니다."),
    PWD_EXCEED_LIMIT("PWD_EXCEED_LIMIT", "비밀번호 오류 5회 초과로 잠금 처리되었습니다. 로그인하시려면 관리자에게 문의 해 주세요."),
    ID_PWD_FAIL("ID_PWD_FAIL", "비밀번호 오류입니다.\n오류 횟수 초과시 계정 잠금 처리됩니다.(%d회 / %d회)"),
    LOGIN_POSS_FAIL("LOGIN_POSS_FAIL", "계정이 활성화되지 않았습니다. 로그인하시려면 관리자에게 문의 해 주세요."),
    USER_STAT_FAIL("USER_STAT_FAIL", "계정 상태가 재직 상태가 아닙니다. 로그인하시려면 관리자에게 문의 해 주세요."),
    UNKNOWN_ERR("UNKNOWN_ERR", "인증이 실패하였습니다. 계정 등록 여부를 관리자에게 확인 바랍니다.")
}
