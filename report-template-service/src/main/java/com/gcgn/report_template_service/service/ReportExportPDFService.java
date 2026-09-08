package com.gcgn.report_template_service.service;

import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.gcgn.report_template_service.testCode.TestCode;
import com.gcgn.report_template_service.util.MySuitUtil;

@Service
@Slf4j
public class ReportExportPDFService {
    public HashMap<String, Object> exportPDF(Map<String, String> exportMap, String requestNumber) throws Exception {
        //log.info("Report PDF export started.");
        com.fasterxml.jackson.databind.ObjectMapper jsonSring = new com.fasterxml.jackson.databind.ObjectMapper();
        String sUrl = "http://172.19.208.203:8080/MYSUIT/ubiform.do";

        List<HashMap<String, Object>> arrParamList = new ArrayList<HashMap<String, Object>>();
        HashMap<String, Object> objFormInfo = new HashMap<String, Object>();
        TestCode testCode = new TestCode();
        String tCode = "";
        String footerName = "";
        String kokrYn = "";
        String dataRow = "";
        try {
            tCode = exportMap.get("tCode");
            footerName = exportMap.get("footerName").toString().replaceAll("\"","");
            kokrYn = exportMap.get("kokrYn").toString().replaceAll("\"","");
            objFormInfo.put("projectName", "gcgenome/report/" + testCode.projectName(tCode));              // 프로젝트명
            objFormInfo.put("formName", tCode);                                // 서식명

            exportMap.put("imgFlpth", "http://172.19.208.203:8080/MYSUIT/data/lims/resources/MYSUIT");
            exportMap.put("code", tCode);    // 쿼리에디터 전달 파라미터
            //log.info("medicalInstitution ======================== "+testDtoMap.get("medicalInstitution").toString());
            //log.info("relation ======================== "+testDtoMap.get("relation").toString());

            //exportMap.put("footerName", footerName);
            exportMap.put("footerName", "GC");
            exportMap.put("kokrYn", kokrYn);
            //exportMap.put("tstReqDt", requestNumber.substring(0,8)); // 접수일자
            //exportMap.put("tstReqNo", requestNumber.substring(requestNumber.length()-7,requestNumber.length())); // 접수번호
            exportMap.put("tstReqDt","20251106");
            exportMap.put("tstReqNo","9710902");
            String[] projectSet = testCode.projectSet(tCode);
            exportMap.put("titleAlign", projectSet[1]);
            exportMap.put("titleColor", projectSet[2]);
            exportMap.put("lineColor", projectSet[3]);
            exportMap.put("bgColor", projectSet[4]);
            exportMap.put("titleImgUrl", projectSet[5]);
            log.info("code ======================== "+exportMap.get("code").toString());
            log.info("inspector ======================== "+exportMap.get("inspector").toString());
            log.info("reporter ======================== "+exportMap.get("reporter").toString());
            log.info("reviewer ======================== "+exportMap.get("reviewer").toString());
            log.info("footerName ======================== "+exportMap.get("footerName").toString());
            log.info("kokrYn ======================== "+exportMap.get("kokrYn").toString());
            log.info("tstReqDt ======================== "+exportMap.get("tstReqDt").toString());
            log.info("tstReqNo ======================== "+exportMap.get("tstReqNo").toString());
            log.info("titleAlign ======================== "+exportMap.get("titleAlign").toString());
            log.info("titleColor ======================== "+exportMap.get("titleColor").toString());
            log.info("lineColor ======================== "+exportMap.get("lineColor").toString());
            log.info("bgColor ======================== "+exportMap.get("bgColor").toString());
            log.info("titleImgUrl ======================== "+exportMap.get("titleImgUrl").toString());
            objFormInfo.put("parameter", exportMap);
            arrParamList.add(0, objFormInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, String> paramList = new HashMap<String, String>();
        paramList.put("METHOD_NAME", "exportServerSide");
        paramList.put("CALL", "VIEWER5");
        paramList.put("FILE_TYPE", "exec");
        paramList.put("MULTI_FORM_TYPE", "M");
        paramList.put("UB_FORMLIST_INFO", URLEncoder.encode(jsonSring.writeValueAsString(arrParamList), "UTF-8"));

        paramList.put("UB_EXPORT_FILE_TYPE", "PDF");
        paramList.put("UB_EXPORT_FILE_PATH", "D:/report/report/"); // 저장할 파일 경로
        paramList.put("UB_EXPORT_FILE_NAME" , tCode); // 저장할 파일 명

        // return type : BASE 64 (파일생성과 같이 사용가능)
        // paramList.put("RTN_INCLUDE_B64"     ,"true");

        // return type : 파일생성
        // paramList.put("EXPORT_RESULT_TYPE"  ,"FILE"); // binary return

        // 결과 return
        HashMap<String, Object> ubRtnMap = MySuitUtil.ubExportServerSide(paramList, sUrl);

        HashMap<String, Object> ubRtnMapResult = (HashMap<String, Object>) ubRtnMap.get("Result");
        HashMap<String, Object> ubRtnMapData = (HashMap<String, Object>) ubRtnMap.get("Data");
        //log.info("======================"+ubRtnMapResult.toString());
        //log.info("======================"+ubRtnMapData.toString());

        //log.info("Report PDF export end.");
        return ubRtnMapResult;
    }

    public String dataReplace(String data) {
        return data.toString().replaceAll("∏","\n");
    }

    public HashMap<String, Object> toMap(String data) throws Exception {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            HashMap<String, Object> dataMap = objectMapper.readValue(data, HashMap.class);
//            for (String key : dataMap.keySet()) {
//                log.info("dataMap2 ==================================" + key + " : " + dataMap.get(key));
//            }
            return dataMap;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public HashMap<String, Object> salesExportPDF(Map<String, String> exportMap) throws Exception {
        //log.info("Report PDF export started.");
        com.fasterxml.jackson.databind.ObjectMapper jsonSring = new com.fasterxml.jackson.databind.ObjectMapper();
        String sUrl = "http://172.19.208.203:8080/MYSUIT/ubiform.do";

        List<HashMap<String, Object>> arrParamList = new ArrayList<HashMap<String, Object>>();
        HashMap<String, Object> objFormInfo = new HashMap<String, Object>();
        String tCode = "";
        try {
            tCode = exportMap.get("tCode");
            objFormInfo.put("projectName", "gcgn_sales");              // 프로젝트명
            objFormInfo.put("formName", tCode);                                // 서식명

            exportMap.put("imgFlpth", "http://172.19.208.203:8080/MYSUIT/data/lims/resources/MYSUIT");
            exportMap.put("code", tCode);    // 쿼리에디터 전달 파라미터

            log.info("code ======================== "+exportMap.get("code").toString());
            log.info("inspector ======================== "+exportMap.get("inspector").toString());
            log.info("reporter ======================== "+exportMap.get("reporter").toString());
            log.info("reviewer ======================== "+exportMap.get("reviewer").toString());
            objFormInfo.put("parameter", exportMap);
            arrParamList.add(0, objFormInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<String, String> paramList = new HashMap<String, String>();
        paramList.put("METHOD_NAME", "exportServerSide");
        paramList.put("CALL", "VIEWER5");
        paramList.put("FILE_TYPE", "exec");
        paramList.put("MULTI_FORM_TYPE", "M");
        paramList.put("UB_FORMLIST_INFO", URLEncoder.encode(jsonSring.writeValueAsString(arrParamList), "UTF-8"));

        paramList.put("UB_EXPORT_FILE_TYPE", "PDF");
        paramList.put("UB_EXPORT_FILE_PATH", "D:/report/invoice/"); // 저장할 파일 경로
        paramList.put("UB_EXPORT_FILE_NAME" , tCode); // 저장할 파일 명

        // return type : BASE 64 (파일생성과 같이 사용가능)
        // paramList.put("RTN_INCLUDE_B64"     ,"true");

        // return type : 파일생성
        // paramList.put("EXPORT_RESULT_TYPE"  ,"FILE"); // binary return

        // 결과 return
        HashMap<String, Object> ubRtnMap = MySuitUtil.ubExportServerSide(paramList, sUrl);

        HashMap<String, Object> ubRtnMapResult = (HashMap<String, Object>) ubRtnMap.get("Result");
        HashMap<String, Object> ubRtnMapData = (HashMap<String, Object>) ubRtnMap.get("Data");
        //log.info("======================"+ubRtnMapResult.toString());
        //log.info("======================"+ubRtnMapData.toString());

        //log.info("Report PDF export end.");
        return ubRtnMapResult;
    }
}
