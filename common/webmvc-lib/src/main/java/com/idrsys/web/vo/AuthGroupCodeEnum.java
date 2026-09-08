package com.idrsys.web.vo;

public enum AuthGroupCodeEnum {
    LF_SUPER("내부 메인 관리자", 1),
    LF_ADMIN("내부 일반 관리자", 1),
    EX_SUPER("검진기관 메인 관리자", 1),
    EX_ADMIN("검진기관 일반 관리자", 1),
    CUST_SUPER("고객사 메인 관리자", 1),
    CUST_ADMIN("고객사 일반 관리자", 1);

    private String codeName;
    private int priority;

    AuthGroupCodeEnum(String codeName, int priority) {
        this.codeName = codeName;
        this.priority = priority;
    }

    public String getCodeName() {
        return codeName;
    }

    public int getPriority() {
        return priority;
    }
}
