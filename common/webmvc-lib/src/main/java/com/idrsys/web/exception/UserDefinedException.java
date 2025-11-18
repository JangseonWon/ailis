package com.idrsys.web.exception;

import org.apache.commons.lang3.StringUtils;

public class UserDefinedException extends RuntimeException {
    private static final long serialVersionUID = 5958419494937619549L;

    private String errorCode = "";

    public UserDefinedException() {
        super();
    }

    public UserDefinedException(Throwable cause) {
        super(cause);
    }

    public UserDefinedException(String message) {
        super(message);
    }

    public UserDefinedException(String message, Throwable cause) {
        super(message, cause);
    }

    public UserDefinedException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public UserDefinedException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
