package com.gcgn.report_template_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gcgn.report_template_service.service.ReportExportPDFService;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/")
@Slf4j
public class ReportTemplateController extends AbstractController {

    @Autowired
    ReportExportPDFService  reportExportPDFService;

    @GetMapping("")
    public String getReport(Model model) {
        log.info("get start =====================");
        model.addAttribute("templateName", "report001");
        return "index.html";
    }

    @PostMapping("api/reportTemplate")
    @ResponseBody
    public String apiReportTemplate(@RequestBody HashMap<String, Object> reportData) throws Exception {
        JSONObject returnParams = new JSONObject();
        ObjectMapper mapper = new ObjectMapper();
        try {
            //log.info("reportTemplate api post start =====================");
            Map<String, String> exportMap = new HashMap<>();
            String sDataSet = reportData.get("dataSet").toString();
            String[] dataSet = new String[]{""};
            if(sDataSet != "") {
                dataSet = sDataSet.split("#@#");
            }
            String tCode = "";
            String dataRow = "";
            String requestNumber = "";
            for(int i = 0; i < dataSet.length; i++) {
                String dataName = "";
                if(sDataSet != "") {
                    dataName = dataSet[i].toString().replace("\"", "");
                }
                log.info("dataSet ====================="+dataName);
                log.info("dataSet ====================="+reportData.get(dataName+"testInfo").toString());
                tCode = reportExportPDFService.toMap(reportData.get(dataName+"testInfo").toString()).get("code").toString();
                if(i>0) {dataRow = ""+(i+1);}
                HashMap<String, Object> testDtoMap = reportExportPDFService.toMap(reportData.get(dataName+"testDto").toString());
                exportMap.put("inspector"+dataRow, testDtoMap.get("inspector").toString());
                exportMap.put("reporter"+dataRow, testDtoMap.get("reporter").toString());
                exportMap.put("reviewer"+dataRow, testDtoMap.get("reviewer").toString());
                requestNumber = testDtoMap.get("requestNumber").toString().replaceAll("-","");
                exportMap.put(dataName+"testInfo", reportExportPDFService.dataReplace(reportData.get(dataName+"testInfo").toString()));
                exportMap.put(dataName+"testDto", reportExportPDFService.dataReplace(reportData.get(dataName+"testDto").toString()));
                if(reportData.get(dataName+"addendum") != null) {
                    exportMap.put(dataName+"addendum", reportData.get(dataName+"addendum").toString());
                }
                if(reportData.get(dataName+"report") != null) {
                    exportMap.put(dataName+"report", reportData.get(dataName+"report").toString());
                }
                if(reportData.get(dataName+"resultList") != null) {
                    exportMap.put(dataName+"resultList", reportData.get(dataName+"resultList").toString());
                }
                if(reportData.get(dataName+"variants") != null) {
                    exportMap.put(dataName+"variants", reportData.get(dataName+"variants").toString());
                }
                if(reportData.get(dataName+"variants2") != null) {
                    exportMap.put(dataName+"variants2", reportData.get(dataName+"variants2").toString());
                }
                if(reportData.get(dataName+"variants3") != null) {
                    exportMap.put(dataName+"variants3", reportData.get(dataName+"variants3").toString());
                }
                if(reportData.get(dataName+"mlpaResult") != null) {
                    exportMap.put(dataName+"mlpaResult", reportData.get(dataName+"mlpaResult").toString());
                }
                if(reportData.get(dataName+"qc") != null) {
                    exportMap.put(dataName+"qc", reportData.get(dataName+"qc").toString());
                }
                if(reportData.get(dataName+"hyper") != null) {
                    exportMap.put(dataName+"hyper", reportData.get(dataName+"hyper").toString());
                }
                if(reportData.get(dataName+"gene") != null) {
                    exportMap.put(dataName+"gene", reportData.get(dataName+"gene").toString());
                }
                if(reportData.get(dataName+"geneList") != null) {
                    exportMap.put(dataName+"geneList", reportData.get(dataName+"geneList").toString());

                    //log.info("geneList ====================="+reportData.get(dataName+"geneList").toString());
                }
                if(reportData.get(dataName+"geneList2") != null) {
                    exportMap.put(dataName+"geneList2", reportData.get(dataName+"geneList2").toString());
                }
                if(reportData.get(dataName+"geneList3") != null) {
                    exportMap.put(dataName+"geneList3", reportData.get(dataName+"geneList3").toString());
                }
                if(reportData.get(dataName+"riskList") != null) {
                    exportMap.put(dataName+"riskList", reportData.get(dataName+"riskList").toString());
                }
                if(reportData.get(dataName+"riskList2") != null) {
                    exportMap.put(dataName+"riskList2", reportData.get(dataName+"riskList2").toString());
                }
                if(reportData.get(dataName+"indentList") != null) {
                    exportMap.put(dataName+"indentList", reportData.get(dataName+"indentList").toString());
                }
                if(reportData.get(dataName+"indentList2") != null) {
                    exportMap.put(dataName+"indentList2", reportData.get(dataName+"indentList2").toString());
                }
                if(reportData.get(dataName+"indentList3") != null) {
                    exportMap.put(dataName+"indentList3", reportData.get(dataName+"indentList3").toString());
                }
                if(reportData.get(dataName+"indentList4") != null) {
                    exportMap.put(dataName+"indentList4", reportData.get(dataName+"indentList4").toString());
                }
                if(reportData.get(dataName+"indentList5") != null) {
                    exportMap.put(dataName+"indentList5", reportData.get(dataName+"indentList5").toString());
                }
                if(reportData.get(dataName+"indentList6") != null) {
                    exportMap.put(dataName+"indentList6", reportData.get(dataName+"indentList6").toString());
                }
                if(reportData.get(dataName+"indentList7") != null) {
                    exportMap.put(dataName+"indentList7", reportData.get(dataName+"indentList7").toString());
                }
                if(reportData.get(dataName+"indentList8") != null) {
                    exportMap.put(dataName+"indentList8", reportData.get(dataName+"indentList8").toString());
                }
                if(reportData.get(dataName+"indentList9") != null) {
                    exportMap.put(dataName+"indentList9", reportData.get(dataName+"indentList9").toString());
                }
                if(reportData.get(dataName+"indentList10") != null) {
                    exportMap.put(dataName+"indentList10", reportData.get(dataName+"indentList10").toString());
                }
                if(reportData.get(dataName+"geneEssentList") != null) {
                    exportMap.put(dataName+"geneEssentList", reportData.get(dataName+"geneEssentList").toString());
                }
                if(reportData.get(dataName+"geneAddList") != null) {
                    exportMap.put(dataName+"geneAddList", reportData.get(dataName+"geneAddList").toString());
                }
                if(reportData.get(dataName+"tableList") != null) {
                    exportMap.put(dataName+"tableList", reportData.get(dataName+"tableList").toString());
                }
                if(reportData.get(dataName+"chartList") != null) {
                    exportMap.put(dataName+"chartList", reportData.get(dataName+"chartList").toString());
                }
                if(reportData.get(dataName+"chartList1") != null) {
                    exportMap.put(dataName+"chartList1", reportData.get(dataName+"chartList1").toString());
                }
                if(reportData.get(dataName+"chartList2") != null) {
                    exportMap.put(dataName+"chartList2", reportData.get(dataName+"chartList2").toString());
                }
                if(reportData.get(dataName+"chartList3") != null) {
                    exportMap.put(dataName+"chartList3", reportData.get(dataName+"chartList3").toString());
                }
                if(reportData.get(dataName+"chartList4") != null) {
                    exportMap.put(dataName+"chartList4", reportData.get(dataName+"chartList4").toString());
                }
                if(reportData.get(dataName+"tp") != null) {
                    exportMap.put(dataName+"tp", reportData.get(dataName+"tp").toString());
                }
                if(reportData.get(dataName+"Tier1") != null) {
                    exportMap.put(dataName+"Tier1", reportData.get(dataName+"Tier1").toString());
                }
                if(reportData.get(dataName+"Tier2") != null) {
                    exportMap.put(dataName+"Tier2", reportData.get(dataName+"Tier2").toString());
                }
                if(reportData.get(dataName+"Tier3") != null) {
                    exportMap.put(dataName+"Tier3", reportData.get(dataName+"Tier3").toString());
                }
                if(reportData.get(dataName+"riskTier2") != null) {
                    exportMap.put(dataName+"riskTier2", reportData.get(dataName+"riskTier2").toString());
                }
                if(reportData.get(dataName+"riskTier3") != null) {
                    exportMap.put(dataName+"riskTier3", reportData.get(dataName+"riskTier3").toString());
                }


            }
            if("T033".equals(tCode) || "T034".equals(tCode)) {
                exportMap.put("testResult", reportData.get("testResult").toString());
            }
            exportMap.put("tCode", tCode);
            exportMap.put("footerName", reportData.get("footerName").toString());
            exportMap.put("kokrYn", reportData.get("kokrYn").toString());
            HashMap<String, Object> rtnMapResult = reportExportPDFService.exportPDF(exportMap, requestNumber);
            String rtnResult = mapper.writeValueAsString(rtnMapResult);
            returnParams.put("rtnResult", rtnResult);

            //log.info("reportTemplate api post end ====================="+filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return returnParams.toString();
    }

    @PostMapping("reportTemplate/reportTemplate")
    //@ResponseBody
    public String reportTemplate(@RequestBody HashMap<String, Object> testInfo, Model model) throws Exception {
        try {
            log.info("reportTemplate start =====================");
            model.addAttribute("testInfo", testInfo);
            log.info("testInfo =====================" + model.getAttribute("testInfo"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "/reportTemplate/reportTemplate.html";
    }

    @GetMapping("api/reportTemplate")
    public String getReportTemplate(Model model) {
        log.info("reportTemplate get start =====================");
        return "/reportTemplate/reportTemplate.html";
    }

    @GetMapping("api/CallPDFSample")
    public String getCallPDFSample(@ModelAttribute HashMap<String, Object> dsHeader, Model model) {
        log.info("CallPDFSample post start =====================");
        model.addAttribute("ds_header", dsHeader);
        log.info("CallPDFSample ====================="+model.getAttribute("ds_header"));
        return "redirect:/reportTemplate/CallPDFSample.html";
    }

    @PostMapping("api/report/sales")
    @ResponseBody
    public String apiReportSales(@RequestBody HashMap<String, Object> reportData) throws Exception {
        JSONObject returnParams = new JSONObject();
        ObjectMapper mapper = new ObjectMapper();
        try {
            //log.info("report sales api post start =====================");
            Map<String, String> exportMap = new HashMap<>();


            //log.info("reportTemplate api post end ====================="+filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return returnParams.toString();
    }

    @GetMapping("api/report/sales")
    public String getApiReportSales(@RequestParam Map<String, String> reportData, Model model) {
        //log.info("sales get start =====================");
        //for (String key : reportData.keySet()) {
        //    log.info("reportData ==================================" + key + " : " + reportData.get(key));
        //}
        model.addAttribute("reportData",reportData);
        String returnUrl = "/reportTemplate/reportView.html";
        if("PRINT".equals(reportData.get("popupType"))) {
            returnUrl = "/reportTemplate/reportPrint.html";
        }
        return returnUrl;
    }
}
