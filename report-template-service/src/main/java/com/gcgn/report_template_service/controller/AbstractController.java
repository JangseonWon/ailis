package com.gcgn.report_template_service.controller;

import com.gcgn.report_template_service.response.GridResponseModel;

public class AbstractController {
    protected GridResponseModel response(String resultCode) {
        GridResponseModel  responseModel = new GridResponseModel();
        responseModel.setCode(resultCode);
        responseModel.setMessage(resultCode);
        return responseModel;
    }
}
