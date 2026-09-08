package com.idrsys.web.exception;

public class ErrorMessage {
    private String errCode;
    private String errType;
    private String message;

    public ErrorMessage(String errType, String message) {
        this("", errType, message);
    }

    public ErrorMessage(String errCode, String errType, String message) {
        this.errCode = errCode;
        this.errType = errType;
        this.message = message;
    }

    public String getErrCode() {
        return errCode;
    }

    public String getErrType() {
        return errType;
    }

    public String getMessage() {
        return message;
    }
}
