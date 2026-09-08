package com.idrsys.web.exception;

import java.util.List;
import java.util.Map;

/**
 * Created by hong on 2018. 6. 10..
 */
public class ErrorFieldMessages {
    private String errType;
    private List<String> errors;
    private Map<String, String> detailFieldErrors;

    public ErrorFieldMessages(String errType, List<String> errors, Map<String, String> detailFieldErrors) {
        this.errType = errType;
        this.errors = errors;
        this.detailFieldErrors = detailFieldErrors;
    }

    public String getErrType() {
        return errType;
    }

    public List<String> getErrors() {
        return errors;
    }

    public Map<String, String> getDetailFieldErrors() {
        return detailFieldErrors;
    }
}
