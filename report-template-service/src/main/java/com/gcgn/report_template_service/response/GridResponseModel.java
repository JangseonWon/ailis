package com.gcgn.report_template_service.response;

import java.io.Serializable;

public class GridResponseModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String message;

    public String getCode() {return code;}
    public void setCode(String code) {this.code = code;}
    public String getMessage() {return message;}
    public void setMessage(String message) {this.message = message;}

}
