package com.greencross.lims.reportExport;

import com.greencross.lims.entity.Request;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.greencross.lims.report.ReportFactory;
import com.greencross.lims.report.builder.AbstractReportDto;
import com.greencross.lims.report.builder.LogoType;
import com.greencross.lims.report.genomescreen.*;
import com.greencross.lims.report.genomescreen.enus.GenomeScreenResourceN089EnUs;
import com.greencross.lims.report.genomescreen.enus.GenomeScreenResourceN090EnUs;
import com.greencross.lims.report.genomescreen.enus.GenomeScreenTemplateN089EnUs;
import com.greencross.lims.report.genomescreen.enus.GenomeScreenTemplateN090EnUs;
import com.greencross.lims.report.genomescreen.kokr.*;
import com.greencross.lims.report.mrd.MrdDto;
import com.greencross.lims.report.mrd.MrdScreenDto;
import com.greencross.lims.report.mrd.kokr.MrdResourceKoKr;
import com.greencross.lims.report.mrd.kokr.MrdTemplateKoKr;
import com.greencross.lims.report.mrd.kokr.MrdScreenResourceKoKr;
import com.greencross.lims.report.mrd.kokr.MrdScreenTemplateKoKr;
import com.greencross.lims.report.panel.enus.*;
import com.greencross.lims.report.single.SingleGeneTemplate;
import com.greencross.lims.report.hrd.HrdDto;
import com.greencross.lims.report.hrd.HrdTemplate;
import com.greencross.lims.report.hrd.enus.HrdResourceEnUs;
import com.greencross.lims.report.hrd.enus.HrdTemplateEnUs;
import com.greencross.lims.report.hrd.kokr.HrdResourceKoKr;
import com.greencross.lims.report.hrd.kokr.HrdTemplateKoKr;
import com.greencross.lims.report.single.kokr.SingleGeneResourceKoKr;
import com.greencross.lims.report.single.kokr.SingleGeneTemplateKoKr;
import com.greencross.lims.report.bloodcancer.enus.BloodCancerTemplateEnUs;
import com.greencross.lims.report.bloodcancer.kokr.BloodCancerTemplateKoKr;
import com.greencross.lims.report.bloodcancer.BloodCancerDto;
import com.greencross.lims.report.bloodcancer.BloodCancerResource;
import com.greencross.lims.report.bloodcancer.BloodCancerTemplate;
import com.greencross.lims.report.solidtumor2.SolidTumorDto;
import com.greencross.lims.report.tmp.N159Dto;
import com.greencross.lims.report.tmp.N159ResourceKoKr;
import com.greencross.lims.report.tmp.N159Template;
import com.greencross.lims.report.tmp.N159TemplateKoKr;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
//import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.greencross.lims.report.ReportUtil.isLabsRequest;

public class ReportData {
    private LogoType logoType;
    private static final NumberFormat fmtNumber = NumberFormat.getInstance();
    private static final NumberFormat fmtPrecision = new DecimalFormat("0.0");
    private static final NumberFormat fmtPrecision2 = new DecimalFormat("0.00#");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final static float GRAPH_HEIGHT = 110;
    private final static float RISK_SUMMARY_WIDTH = 180;

    public void reportPdf(String service, Request request, ReportFactory<?> builder) throws Exception {
        System.out.println("=========================================44444444444444444444");

        TestCode testCode = new TestCode();

        Object testInfo = builder.testInfo();
        Object dto = builder.testDto();

        String testGubun = testCode.testGubun(service);
        String reportReqParams = reportReqParamsToMap(request, testInfo, dto, testGubun);
        System.out.println("==================reportReqParams: ===================" + reportReqParams);
        ReportExportPDF reportExportPDF = new ReportExportPDF();
        reportExportPDF.reportCallTest(reportReqParams);
        System.out.println("=========================================5555555555555555555");
    }

    public String reportReqParamsToMap(Request request, Object testInfo, Object dto, String testGubun) throws Exception {
        String reportReqParams = "";
        JSONObject reqParams  = new JSONObject();
        Map<String, Object> mapParams = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        dto = testDtoSet(dto);
        //System.out.println("==================================================="+testInfo);
        if(testGubun.equals("WES") || testGubun.equals("DGS") || testGubun.equals("HRD") || testGubun.equals("SINGLE") || testGubun.equals("SANGER")
                || testGubun.equals("PANEL") || testGubun.equals("PANELENUS")
                || testGubun.equals("MRD") || testGubun.equals("MRDSCREEN") || testGubun.equals("N159")
                || testGubun.equals("GENEPLUS") || testGubun.equals("SOLIDTUMOR2") || testGubun.equals("BLOODCANCER")
                || testGubun.equals("GENOMESCREEN1") || testGubun.equals("GENOMESCREEN2") || testGubun.equals("GENOMESCREEN3")
                || testGubun.equals("GENOMESCREEN4") || testGubun.equals("GENOMESCREEN5") || testGubun.equals("GENOMESCREEN6")
                || testGubun.equals("GENOMESCREEN7") || testGubun.equals("GENOMESCREEN8") || testGubun.equals("GENOMESCREEN9")
        ) {
            try {reqParams = oToMap(testInfo, dto, testGubun);
            } catch (Exception e) {e.printStackTrace();}
        } else if(testGubun.equals("WESSINGLE")) {
            com.gcgenome.lims.test.wes.TestWithSingleInfo wstestInfo =  (com.gcgenome.lims.test.wes.TestWithSingleInfo) testInfo;
            com.greencross.lims.report.wes.WesWithSingleDto wsDto = (com.greencross.lims.report.wes.WesWithSingleDto) dto;
            try {
                ReportDataSet wReportDataSet = wesToMap(wstestInfo, wsDto.wes(), "WESSINGLE");// reportDataSet(, wsDto.wes(), "WES");
                ReportDataSet sReportDataSet = reportDataSet(wstestInfo.single(), wsDto.single(), "SINGLE");
                ReportDataSet[] ReportDataSets = new ReportDataSet[]{wReportDataSet, sReportDataSet};
                String[] setNames = new String[]{"wes", "single"};
                reqParams = jsonObjectSet(ReportDataSets, setNames);
                mapParams.put("dataSet","wes#@#single");
                reqParams.put("dataSet",mapper.writeValueAsString(mapParams.get("dataSet")));
                mapParams.put("i18n",wstestInfo.i18n());
                reqParams.put("i18n",mapper.writeValueAsString(mapParams.get("i18n")));
            } catch (Exception e) {e.printStackTrace();}
        } else {
            reqParams = reportReqParams(testInfo, dto, request.pk().service());
            String[] infoIds = new String[]{"i18n"};
            for(java.lang.reflect.Field f : testInfo.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                String underscoreField = f.getName();//CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, f.getName());
                boolean idBool = true;
                for(String id : infoIds) {if(id.equals(underscoreField)) {idBool = false;break;}}
                if(idBool) {continue;}

                Object data = null;
                try {data = f.get(testInfo);
                } catch (IllegalAccessException e) {e.printStackTrace();}

                if (data != null) {mapParams.put("i18n",data);
                } else {mapParams.put("i18n","");}
            }
            reqParams.put("i18n",mapper.writeValueAsString(mapParams.get("i18n")));
        }

        if(!testGubun.equals("WESSINGLE")) {
            mapParams.put("dataSet","");
            reqParams.put("dataSet",mapper.writeValueAsString(mapParams.get("dataSet")));
        }

        if(request != null && "ON122".equals( request.pk().service())) {       //panel
            mapParams.put("footerName","GC");
        }else if("SOLIDTUMOR2".equals(testGubun) || "HRD".equals(testGubun)) {

            if("KOKR".equalsIgnoreCase(reqParams.get("i18n").toString()) || "".equalsIgnoreCase(reqParams.get("i18n").toString())){
                if(isLabsRequest(request.sample())) {
                    mapParams.put("footerName","GCL");
                }else{
                    mapParams.put("footerName","GCGN");
                }
            }else if("ENUS".equalsIgnoreCase(reqParams.get("i18n").toString())){
                if(isLabsRequest(request.sample())) {
                    mapParams.put("footerName","GCL");
                }else{
                    mapParams.put("footerName","GC");
                }
            }

        }else if("BLOODCANER".equals(testGubun)) {

            if("KOKR".equalsIgnoreCase(reqParams.get("i18n").toString()) || "".equalsIgnoreCase(reqParams.get("i18n").toString())){
                if(isLabsRequest(request.sample())) {
                    mapParams.put("footerName","GCL");
                }else{
                    mapParams.put("footerName","GC");
                }
            }else if("ENUS".equalsIgnoreCase(reqParams.get("i18n").toString())){

                if ("ON104".equals(request.pk().service()) || "ON064".equals(request.pk().service()) || "ON065".equals(request.pk().service())
                        || "ON082".equals(request.pk().service()) || "ON083".equals(request.pk().service()) ) {

                    if(isLabsRequest(request.sample())) {
                        mapParams.put("footerName","GCL");
                    }else{
                        mapParams.put("footerName","GC");
                    }
                }else{
                    if(isLabsRequest(request.sample())) {
                        mapParams.put("footerName","GCL");
                    }else{
                        mapParams.put("footerName","GCGN");
                    }
                }

            }

        }else if(request != null && isLabsRequest(request.sample())) {
            if("SANGER".equals(testGubun)) {
                if("S022".equals(request.pk().service())) {     //sanger
                    mapParams.put("footerName","GCL");
                }else{
                    mapParams.put("footerName","GC");
                }
            }else{
                mapParams.put("footerName","GCL");
            }
        } else if("GENOMESCREEN1".equals(testGubun) || "GENOMESCREEN2".equals(testGubun) || "GENOMESCREEN3".equals(testGubun)
                || "GENOMESCREEN5".equals(testGubun) || "GENOMESCREEN6".equals(testGubun) || "GENOMESCREEN7".equals(testGubun)
                || "GENOMESCREEN9".equals(testGubun)  ) {
            mapParams.put("footerName","GC");
        } else if("GENOMESCREEN4".equals(testGubun)) {
            mapParams.put("footerName","GCGN");
        } else if("GENOMESCREEN8".equals(testGubun)) {
            mapParams.put("footerName","GC");
        } else {
            mapParams.put("footerName","GCGN");
        }
        String i18nYn = "N";
        for (String key : mapParams.keySet()) {if("i18n".equals(key)) {i18nYn = "Y";}}
        if ("Y".equals(i18nYn) && reqParams.get("i18n") != null && "KOKR".equalsIgnoreCase(reqParams.get("i18n").toString())) {
        } else {mapParams.put("kokrYn", "N");}
        reqParams.put("footerName", mapper.writeValueAsString(mapParams.get("footerName")));
        reqParams.put("kokrYn", mapper.writeValueAsString(mapParams.get("kokrYn")));
        //System.out.println("footerName ======================================= "+reqParams.get("footerName"));
        //System.out.println("kokrYn ======================================= "+reqParams.get("kokrYn"));
        //System.out.println("검사코드 :  ======================================= "+request.pk().service());
        reportReqParams = reqParams.toString();
        return reportReqParams;
    }

    private JSONObject oToMap(Object oTestInfo, Object oDto, String testGubun) throws Exception {
        ReportDataSet reportDataSet = reportDataSet(oTestInfo, oDto, testGubun);
        ReportDataSet[] ReportDataSets = new ReportDataSet[]{reportDataSet};
        String[] setNames = new String[]{""};
        return jsonObjectSet(ReportDataSets, setNames);
    }

    private ReportDataSet reportDataSet(Object oTestInfo, Object oDto, String testGubun) throws Exception {
        ReportDataSet reportDataSet = null;
        if("WES".equals(testGubun)) {
            reportDataSet = wesToMap(oTestInfo, oDto, testGubun);
        } else if("DGS".equals(testGubun)) {
            reportDataSet = dgsToMap(oTestInfo, oDto);
        } else if("HRD".equals(testGubun)) {
            reportDataSet = hrdToMap(oTestInfo, oDto);
        } else if("SINGLE".equals(testGubun)) {
            reportDataSet = singleToMap(oTestInfo, oDto);
        } else if("SANGER".equals(testGubun)) {
            reportDataSet = sangerToMap(oTestInfo, oDto);
        } else if("PANEL".equals(testGubun)) {
            reportDataSet = panelToMap(oTestInfo, oDto);
        } else if("PANELENUS".equals(testGubun)) {
            reportDataSet = panelEnusToMap(oTestInfo, oDto);
        } else if("MRD".equals(testGubun)) {
            reportDataSet = mrdToMap(oTestInfo, oDto);
        } else if("MRDSCREEN".equals(testGubun)) {
            reportDataSet = mrdScreenToMap(oTestInfo, oDto);
        } else if("N159".equals(testGubun)) {
            reportDataSet = N159ToMap(oTestInfo, oDto);
        } else if("GENEPLUS".equals(testGubun)) {
            reportDataSet = geneplusToMap(oTestInfo, oDto);
        } else if("SOLIDTUMOR2".equals(testGubun)) {
            reportDataSet = solidTumor2ToMap(oTestInfo, oDto);
        } else if("BLOODCANCER".equals(testGubun)) {
            reportDataSet = bloodCancerToMap(oTestInfo, oDto);
        } else if("GENOMESCREEN1".equals(testGubun)) {              //N087, J020, ON087
            reportDataSet = genomeScreenToMap1(oTestInfo, oDto);
        } else if("GENOMESCREEN2".equals(testGubun)) {              //N088, J021, ON088
            reportDataSet = genomeScreenToMap2(oTestInfo, oDto);
        } else if("GENOMESCREEN3".equals(testGubun)) {              //N089, J019, N075, N112
            reportDataSet = genomeScreenToMap3(oTestInfo, oDto);
        } else if("GENOMESCREEN4".equals(testGubun)) {              //ON089(영문)
            reportDataSet = genomeScreenToMap4(oTestInfo, oDto);
        } else if("GENOMESCREEN5".equals(testGubun)) {              //N185
            reportDataSet = genomeScreenToMap5(oTestInfo, oDto);
        } else if("GENOMESCREEN6".equals(testGubun)) {              //N090, J018
            reportDataSet = genomeScreenToMap6(oTestInfo, oDto);
        } else if("GENOMESCREEN7".equals(testGubun)) {              //N074
            reportDataSet = genomeScreenToMap7(oTestInfo, oDto);
        } else if("GENOMESCREEN8".equals(testGubun)) {              //ON090(영문)
            reportDataSet = genomeScreenToMap8(oTestInfo, oDto);
        } else if("GENOMESCREEN9".equals(testGubun)) {              //N101, N111
            reportDataSet = genomeScreenToMap9(oTestInfo, oDto);
        } else {

        }
        return reportDataSet;
    }

    private JSONObject jsonObjectSet(ReportDataSet[] reportDataSets,String[] setNames) {
        JSONObject reqParams = new JSONObject();
        ObjectMapper mapper = new ObjectMapper();
        try {
            for(int i = 0; i < reportDataSets.length; i++) {
                ReportDataSet reportDataSet = reportDataSets[i];
                String setName = setNames[i];
                Map<String, Map<String, Object>> mapParams = reportDataSet.mapParams;
                reqParams.put(setName+"testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
                reqParams.put(setName+"testDto", mapper.writeValueAsString(mapParams.get("testDto")));
                reqParams.put(setName+"addendum", mapper.writeValueAsString(reportDataSet.addendumMap));
                reqParams.put(setName+"report", mapper.writeValueAsString(reportDataSet.reportMap));
                reqParams.put(setName+"variants", reportDataSet.variantArr);
                reqParams.put(setName+"variants2", reportDataSet.variantArr2);
                reqParams.put(setName+"variants3", reportDataSet.variantArr3);
                reqParams.put(setName+"mlpaResult", mapper.writeValueAsString(reportDataSet.mlpaResultMap));
                reqParams.put(setName+"i18n", mapParams.get("testInfo").get("i18n"));
                reqParams.put(setName+"resultList", reportDataSet.resultList);
                reqParams.put(setName+"qc", mapper.writeValueAsString(reportDataSet.qcMap));
                reqParams.put(setName+"hyper", mapper.writeValueAsString(reportDataSet.hyperMap));
                reqParams.put(setName+"gene", mapper.writeValueAsString(reportDataSet.geneMap));
                reqParams.put(setName+"geneList", reportDataSet.geneList);
                reqParams.put(setName+"geneList2", reportDataSet.geneList2);
                reqParams.put(setName+"geneList3", reportDataSet.geneList3);
                reqParams.put(setName+"riskList", reportDataSet.riskList);      //지놈스크린 검사결과요약
                reqParams.put(setName+"riskList2", reportDataSet.riskList2);      //지놈스크린 검사결과요약
                reqParams.put(setName+"indentList", reportDataSet.indentList);  //들여쓰기 (singel, sanger, geneplus)
                reqParams.put(setName+"indentList2", reportDataSet.indentList2);  //들여쓰기 (hrd)
                reqParams.put(setName+"indentList3", reportDataSet.indentList3);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList4", reportDataSet.indentList4);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList5", reportDataSet.indentList5);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList6", reportDataSet.indentList6);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList7", reportDataSet.indentList7);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList8", reportDataSet.indentList8);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList9", reportDataSet.indentList9);  //들여쓰기 지놈스크린
                reqParams.put(setName+"indentList10", reportDataSet.indentList10);  //들여쓰기 지놈스크린
                reqParams.put(setName+"geneEssentList", reportDataSet.geneEssentList);  //필수유전자정보 (hrd)
                reqParams.put(setName+"geneAddList", reportDataSet.geneAddList);  //추가유전자정보 (hrd)
                reqParams.put(setName+"tableList", reportDataSet.tableList);  //표형태
                reqParams.put(setName+"chartList", reportDataSet.chartList);  //차트 (mrd)
                reqParams.put(setName+"chartList1", reportDataSet.chartList1);  //차트3 (지놈스크린)
                reqParams.put(setName+"chartList2", reportDataSet.chartList2);  //차트2 (지놈스크린)
                reqParams.put(setName+"chartList3", reportDataSet.chartList3);  //차트3 (지놈스크린)
                reqParams.put(setName+"chartList4", reportDataSet.chartList4);  //차트3 (지놈스크린)
                reqParams.put(setName+"tp", mapper.writeValueAsString(reportDataSet.tpMap));   //지놈스크린
                reqParams.put(setName+"Tier1", reportDataSet.Tier1);            //지놈스크린
                reqParams.put(setName+"Tier2", reportDataSet.Tier2);            //지놈스크린
                reqParams.put(setName+"Tier3", reportDataSet.Tier3);            //지놈스크린
                reqParams.put(setName+"riskTier2", reportDataSet.riskTier2);            //지놈스크린
                reqParams.put(setName+"riskTier3", reportDataSet.riskTier3);            //지놈스크린
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return reqParams;
    }

    public JSONObject reportReqParams(Object testInfo,Object dto, String code) throws Exception {
        JSONObject reqParams = new JSONObject();
        ObjectMapper mapper = new ObjectMapper();
        try {
            Map<String, Map<String, Object>> mapParams = mapParams(testInfo, dto);
            JSONObject jo = new JSONObject();
            jo.put("testInfo", testInfo);
            Map<String, Object> testInfoMap = dtoToMapTestData(jo.get("testInfo").toString());
            //System.out.println("검사코드 code~~~~~~~~~~~~~~~~~ : " + code );
            if("S051".equals(code)){
                mapParams.get("testDto").put("inspector","김경미");
                mapParams.get("testDto").put("reporter","설창안");
                mapParams.get("testDto").put("reviewer","이청화");
            }else if("T033".equals(code) || "T034".equals(code)) {
                mapParams.get("testDto").put("inspector","김다솜");
                mapParams.get("testDto").put("reporter","조은해");
                mapParams.get("testDto").put("reviewer","설창안");
                jo.put("hgvsc",testInfoMap.get("hgvsc"));
                //System.out.println("hgvsc================================="+jo.get("hgvsc"));
                if("Not Detected".equals(mapParams.get("testDto").get("result")) && jo.get("hgvsc") != null && !"".equals(jo.get("hgvsc"))) {
                    List<String> testResultList =new ArrayList<>();
                    String[] hgvscArr = jo.get("hgvsc").toString().replace("[","").replace("]","").split(", ");
                    //System.out.println("hgvscArr.length================================="+hgvscArr.length);
                    for (int i = 0; i < hgvscArr.length; i++) {
                        Map<String, Object> rowMap = new HashMap<>();
                        rowMap.put("gene", testInfoMap.get("gene"));
                        rowMap.put("hgvsc", hgvscArr[i]);
                        rowMap.put("hgvsp", testInfoMap.get("hgvsp"));
                        rowMap.put("result", mapParams.get("testDto").get("result"));
                        rowMap.put("vaf", mapParams.get("testDto").get("vaf"));
                        jo.put("rowMap", rowMap);
                        testResultList.add(jo.get("rowMap").toString());
                    }
                    reqParams.put("testResult", new JSONArray(testResultList));
                } else {
                    List<String> testResultList =new ArrayList<>();
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("gene", testInfoMap.get("gene"));
                    rowMap.put("hgvsc", mapParams.get("testDto").get("hgvsc"));
                    rowMap.put("hgvsp", testInfoMap.get("hgvsp"));
                    rowMap.put("result", mapParams.get("testDto").get("result"));
                    rowMap.put("vaf", mapParams.get("testDto").get("vaf"));
                    jo.put("rowMap", rowMap);
                    testResultList.add(jo.get("rowMap").toString());
                    reqParams.put("testResult", new JSONArray(testResultList));
                }
            }
            //System.out.println("mapParams testInfo================================="+mapParams.get("testInfo"));
            reqParams.put("testInfo", mapper.writeValueAsString(testInfoMap));
            reqParams.put("testDto", mapper.writeValueAsString(mapParams.get("testDto")));
            //System.out.println("================================="+reqParams);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return reqParams;
    }

    private Map<String, Map<String, Object>> mapParams(Object testInfo,Object dto) {
        Map<String, Map<String, Object>> reMapParams = new HashMap<>();
        JSONObject jo = new JSONObject();
        ObjectMapper objectMapper = new ObjectMapper();
        AbstractReportDto testDto = (AbstractReportDto)dto;

        Map<String, Object> testDtoMap = testDtoMapSet(testDto);

        try {
            jo.put("testInfo", testInfo);
            jo.put("dto", dto);
            Map<String, Object> testInfoMap = toMapTestData(jo.get("testInfo").toString());
            Map<String, Object> dtoMap = dtoToMapTestData(jo.get("dto").toString());
            //System.out.println("meanDepth ================================="+dtoMap.get("meanDepth"));
            if(dtoMap.get("meanDepth") !=null && !dtoMap.get("meanDepth").toString().toUpperCase().contains("X")
                    && !dtoMap.get("meanDepth").toString().toUpperCase().contains("×")) dtoMap.put("meanDepth",dtoMap.get("meanDepth") + "X");
            if(dtoMap.get("x10Coverage") !=null && !dtoMap.get("x10Coverage").toString().toUpperCase().contains("%"))
                dtoMap.put("x10Coverage",dtoMap.get("x10Coverage") + "%");
            testDtoMap.putAll(dtoMap);
            reMapParams.put("testInfo", testInfoMap);
            reMapParams.put("testDto", testDtoMap);
            //System.out.println("================================="+reqParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return reMapParams;
    }

    private Map<String, Object> testDtoMapSet(AbstractReportDto testDto) {
        Map<String, Object> testDtoMap = new HashMap<>();
        testDtoMap.put("medicalInstitution",testDto.medicalInstitution());                       // 의뢰기관
        testDtoMap.put("medicalRecordNumber",emptyCheckToDash(testDto.medicalRecordNumber()));   // 등록번호
        testDtoMap.put("requestNumber",testDto.requestNumber());                                 // 접수번호
        testDtoMap.put("patientName",emptyCheckToDash(testDto.patientName()));                   // 성명
        testDtoMap.put("patientCode",emptyCheckToDash(testDto.patientCode()));                   // 주민번호
        testDtoMap.put("age",emptyCheckToDash(testDto.age()));
        testDtoMap.put("birthDate",emptyCheckToDash(testDto.birthDate()));                       // 생년월일->나이
        testDtoMap.put("sex",emptyCheckToDash(testDto.sex()));                                   // 성별
        testDtoMap.put("ageSex",emptyCheckToDash(age(testDto.age(), testDto.birthDate(), testDto.collectionDate()))+" / "+emptyCheckToDash(testDto.sex())); // 나이/성별
        testDtoMap.put("specimenType",emptyCheckToDash(testDto.specimenType()));                 // 검체종류
        testDtoMap.put("ward",emptyCheckToDash(testDto.ward()));                                 // 병동
        testDtoMap.put("department",emptyCheckToDash(testDto.department()));                     // 진료과
        testDtoMap.put("wardDepartment",emptyCheckToDash(testDto.ward())+" / "+emptyCheckToDash(testDto.department())); // 병동/진료과
        testDtoMap.put("collectionDate",emptyCheckToDash(testDto.collectionDate()));             // 검체채취일
        testDtoMap.put("patientInfo",emptyCheckToDash(testDto.patientInfo()));                   // 임상정보/기타
        testDtoMap.put("physician",emptyCheckToDash(testDto.physician()));                       // 주치의
        testDtoMap.put("receiptDate",emptyCheckToDash(testDto.receiptDate()));                   // 접수일
        testDtoMap.put("reportDate",emptyCheckToDash(testDto.reportDate()));                     // 보고일
        testDtoMap.put("receiptDateReportDate",emptyCheckToDash(testDto.receiptDate())+" / "+emptyCheckToDash(testDto.reportDate())); // 접수일/보고일
        testDtoMap.put("barcode",testDto.barcode());                           // 의뢰기관 바코드(Optional)
        testDtoMap.put("revision",testDto.revision());                         // 개정여부
        //System.out.println("================================="+testDtoMap);
        return testDtoMap;
    }

    private String emptyCheck(Object obj) {
        String reStr = "";
        if(obj != null) {
            if("null".equals(obj)) {
                //System.out.println("1111111111111111111111111111 ==================================");
            } else { reStr =  obj.toString(); }
        }
        return reStr;
    }

    private String emptyCheckToDash(Object obj) {
        String reStr = "-";
        if(obj != null) {
            if("null".equals(obj)) {
                //System.out.println("1111111111111111111111111111 ==================================");
            } else { reStr =  obj.toString(); }
        }
        return reStr;
    }

    private String age(Integer age, LocalDate birth, LocalDate sampling) {
        if(age !=null)		return String.valueOf(age);
        if(birth == null)	return "-";
        LocalDate target = sampling;
        if(sampling == null) target = LocalDate.now();
        return String.valueOf(Period.between(birth, target).getYears());
    }

    private ReportDataSet wesToMap(Object oTestInfo, Object oDto, String testGubun) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.wes.TestInfo testInfo = (com.gcgenome.lims.test.wes.TestInfo) oTestInfo;
        com.greencross.lims.report.wes.WesDto dto = (com.greencross.lims.report.wes.WesDto) oDto;
        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            com.greencross.lims.report.wes.WesDto.Report addendum = dto.addendum();
            com.greencross.lims.report.wes.WesDto.Report report = dto.report();
            Map<String, Object> testInfoMap = null;
            if("WES".equals(testGubun)) {
                testInfoMap = testInfoMapSet(oTestInfo);
            } else {
                testInfoMap = testInfoMapSet(
                        testInfo.code(), testInfo.title(), testInfo.panel(), testInfo.methods(), testInfo.i18n()
                        , testInfo.limitation(), testInfo.isNationalInsuranceTest());
            }
            Map<String, Object> addendumMap  = new HashMap<>();
            if (addendum != null) {
                addendumMap = reportMapSet(addendum.resultText(), addendum.reference(), addendum.omimDisease(), addendum.abbreviation(), addendum.interpretation());
            }
            addendumMap.put("geneIncidentalFindingsLength",com.gcgenome.lims.test.wes.TestWithSingleInfo.GENE_INCIDENTAL_FINDINGS.length);
            reportDataSet.addendumMap = addendumMap;

            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                //System.out.println("reportMap ==================================" + reportMap);
                reportDataSet.reportMap = reportMap;
            }

            com.greencross.lims.report.wes.WesDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            dto.addendum(null);
            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet dgsToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.dgs.TestInfo testInfo = (com.gcgenome.lims.test.dgs.TestInfo) oTestInfo;
        com.greencross.lims.report.dgs.DgsDto dto = (com.greencross.lims.report.dgs.DgsDto) oDto;
        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            com.greencross.lims.report.dgs.DgsDto.Report report = dto.report();
            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);
            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                reportDataSet.reportMap = reportMap;
            }
            //System.out.println("reportMap ==================================" + reportMap);

            com.greencross.lims.report.dgs.DgsDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet hrdToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.hrd.TestInfo testInfo = (com.gcgenome.lims.test.hrd.TestInfo) oTestInfo;
        com.greencross.lims.report.hrd.HrdDto dto = (com.greencross.lims.report.hrd.HrdDto) oDto;
        //dto.interpretation(dto.interpretation().replace(",","，"));

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            //1page
            //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
            HrdTemplate template;
            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서

            HrdDto.Result resultSummary = HrdDto.Result.N;
            if(dto.gi() == HrdDto.Result.P) resultSummary = HrdDto.Result.P;
            if(dto.brcaResult() == HrdDto.Result.P) resultSummary = HrdDto.Result.P;
            if(dto.gi() == HrdDto.Result.F) resultSummary = HrdDto.Result.F;

            HrdDto.Result resultBrcaSummary = HrdDto.Result.N;
            if(dto.brcaResult() == HrdDto.Result.P) resultBrcaSummary = HrdDto.Result.P;
            if(dto.gi() == HrdDto.Result.F) resultBrcaSummary = HrdDto.Result.F;

            //System.out.println("hrd i18n ~~~~~~~~~~~~~~~~~~ : " + testInfo.i18n());
            if("KOKR".equals(testInfo.i18n())){
                template = new HrdTemplateKoKr(new HrdResourceKoKr(doc), testInfo, logoType);
            }else {
                template = new HrdTemplateEnUs(new HrdResourceEnUs(doc), testInfo, logoType);
            }

            PDImageXObject img = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            if(dto.gi() == HrdDto.Result.P) img = template.resource().gene1();
            if(dto.gi() == HrdDto.Result.N) img = template.resource().gene2();
            if(img != null) {
                BufferedImage bufferedImage = img.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            String tier = "";
            String summary = "";
            String newFormattedTier ="";
            HrdDto.HrdDtoGeneResult result;
            String interpretation = "";
            NumberFormat decimals = NumberFormat.getInstance();

            //2page
            //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
            Map<String, Object> geneMap = new HashMap<>();
            List<String> geneList = new ArrayList<>();
            List<String> geneList2 = new ArrayList<>();
            List<String> geneList3 = new ArrayList<>();

            for(int i=0; i< template.testInfo().tiers().length;i++ ) {

                tier = template.testInfo().tiers()[i];
                newFormattedTier = tier.matches(".*\\d+.*") ? tier.toLowerCase().replaceFirst(".", Character.toString(tier.charAt(0)).toUpperCase()) : tier;
                result = dto.details().getOrDefault(newFormattedTier, dto.details().get(tier));

                if("BRCA".equals(tier)) {
                    summary = template.resultToString(dto.brcaResult());
                    if(result!=null && result.variants()!=null && result.variants().length > 0) {
                        for (int y = 0; y < result.variants().length; ++y) {
                            Map<String, Object> rowMap = new HashMap<>();
                            rowMap.put("no", decimals.format((y + 1)));
                            rowMap.put("gene", result.variants()[y].gene());
                            rowMap.put("hgvsc", (result.variants()[y].hgvsc() != null) ? result.variants()[y].hgvsc() : result.variants()[y].dna());
                            rowMap.put("hgvsp", (result.variants()[y].hgvsp() != null) ? result.variants()[y].hgvsp() : result.variants()[y].protein());
                            rowMap.put("vaf", (result.variants()[y].vaf() != null) ? decimals.format(result.variants()[y].vaf()) : "-");
                            rowMap.put("depth", (result.variants()[y].depth() != null) ? decimals.format(result.variants()[y].depth()) : "-");
                            rowMap.put("cosmic", result.variants()[y].cosmic());
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }else{
                        Map<String, Object> norowMap = new HashMap<>();
                        norowMap.put("no", "No variant");
                        JSONObject jo = new JSONObject();
                        jo.put("norowMap", norowMap);
                        geneList.add(jo.get("norowMap").toString());
                    }
                    //System.out.println("BRCA geneList ~~~~~~~~~~~~~~ : " + geneList);
                }else{
                    summary = (result.variants()!=null)?String.valueOf(result.variants().length):"0";

                    if("TIER1".equals(tier)) {
                        if (result != null && result.variants() != null && result.variants().length > 0) {
                            for (int y = 0; y < result.variants().length; ++y) {
                                Map<String, Object> rowMap2 = new HashMap<>();
                                rowMap2.put("no", decimals.format((y + 1)));
                                rowMap2.put("gene", result.variants()[y].gene());
                                rowMap2.put("hgvsc", (result.variants()[y].hgvsc() != null) ? result.variants()[y].hgvsc() : result.variants()[y].dna());
                                rowMap2.put("hgvsp", (result.variants()[y].hgvsp() != null) ? result.variants()[y].hgvsp() : result.variants()[y].protein());
                                rowMap2.put("vaf", (result.variants()[y].vaf() != null) ? decimals.format(result.variants()[y].vaf()) : "-");
                                rowMap2.put("depth", (result.variants()[y].depth() != null) ? decimals.format(result.variants()[y].depth()) : "-");
                                rowMap2.put("cosmic", result.variants()[y].cosmic());
                                JSONObject jo = new JSONObject();
                                jo.put("rowMap2", rowMap2);
                                geneList2.add(jo.get("rowMap2").toString());
                            }
                        }else{
                            Map<String, Object> norowMap2 = new HashMap<>();
                            norowMap2.put("no", "No variant");
                            JSONObject jo = new JSONObject();
                            jo.put("norowMap2", norowMap2);
                            geneList2.add(jo.get("norowMap2").toString());
                        }

                    }
                    //System.out.println("TIER1 geneList2 ~~~~~~~~~~~~~~ : " + geneList2);

                    if("TIER2".equals(tier)) {
                        if (result != null && result.variants() != null && result.variants().length > 0) {
                            for (int y = 0; y < result.variants().length; ++y) {
                                Map<String, Object> rowMap3 = new HashMap<>();
                                rowMap3.put("no", decimals.format((y + 1)));
                                rowMap3.put("gene", result.variants()[y].gene());
                                rowMap3.put("hgvsc", (result.variants()[y].hgvsc() != null) ? result.variants()[y].hgvsc() : result.variants()[y].dna());
                                rowMap3.put("hgvsp", (result.variants()[y].hgvsp() != null) ? result.variants()[y].hgvsp() : result.variants()[y].protein());
                                rowMap3.put("vaf", (result.variants()[y].vaf() != null) ? decimals.format(result.variants()[y].vaf()) : "-");
                                rowMap3.put("depth", (result.variants()[y].depth() != null) ? decimals.format(result.variants()[y].depth()) : "-");
                                rowMap3.put("cosmic", result.variants()[y].cosmic());
                                JSONObject jo = new JSONObject();
                                jo.put("rowMap3", rowMap3);
                                geneList3.add(jo.get("rowMap3").toString());
                            }
                        }else{
                            Map<String, Object> norowMap3 = new HashMap<>();
                            norowMap3.put("no", "No variant");
                            JSONObject jo = new JSONObject();
                            jo.put("norowMap3", norowMap3);
                            geneList3.add(jo.get("norowMap3").toString());
                        }
                    }
                    //System.out.println("TIER2 geneList3 ~~~~~~~~~~~~~~ : " + geneList3);

                }
                geneMap.put("tier"+i, tier);
                geneMap.put("summary"+i, summary);
                geneMap.put("interpretation"+i, result.interpretation());

            } //template.testInfo().tiers() for문
            //System.out.println("최종 geneList ~~~~~~~~~~~~~~ : " + geneList);
            //System.out.println("최종 geneList2 ~~~~~~~~~~~~~~ : " + geneList2);
            //System.out.println("최종 geneList3 ~~~~~~~~~~~~~~ : " + geneList3);

            reportDataSet.geneMap = geneMap;
            reportDataSet.geneList = new JSONArray(geneList);
            reportDataSet.geneList2 = new JSONArray(geneList2);
            reportDataSet.geneList3 = new JSONArray(geneList3);

            //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
            Map<String, Object> reportMap  = new HashMap<>();
            if(template != null) {

                //1page
                reportMap.put("resultSummary", template.resultToString(resultSummary));
                reportMap.put("giSummary", template.resultToString(dto.gi()));
                reportMap.put("resultBrcaSummary", template.resultToString(resultBrcaSummary));
                reportMap.put("giScore", dto.giScore()!=null?dto.giScore():"-");

                //3page
                reportMap.put("lblTestInfo", template.lblTestInfo());
                reportMap.put("lblHrdInfo", template.lblHrdInfo());
                reportMap.put("lblParpInfo", template.lblParpInfo());
                reportMap.put("lblReferences", template.lblReferences());
            }
            reportDataSet.reportMap = reportMap;


            //3page limitations, reference 들여쓰기처리
            //+++++++++++++++++limitations++++++++++++++++++
            if(template.lblLimitations() != null){
                List<String> indentList =new ArrayList<>();

                for(String limitation: template.lblLimitations()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("indent", limitation);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            //+++++++++++++++++reference++++++++++++++++++
            if(template.lblReferences() != null){
                int z=1;
                List<String> indentList2 =new ArrayList<>();

                for(String reference: template.lblReferences()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", String.valueOf(z) + ".");    //NUMBER
                    rowMap.put("indent", reference);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList2.add(jo.get("rowMap").toString());
                    z++;
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //4page
            //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

            List<String> geneEssentList =new ArrayList<>();
            var genesEssent = testInfo.genesEssential();
            int genesEssentRow = 2; // 한 행에 3개의 유전자 정보

            if(genesEssent.length >0){
                for (int i = 0; i < genesEssent.length; i += genesEssentRow) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < genesEssentRow; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < genesEssent.length) {
                            rowMap.put("name"+j, genesEssent[geneIndex].name());
                            rowMap.put("exon"+j, genesEssent[geneIndex].exon());
                            rowMap.put("reference"+j, genesEssent[geneIndex].reference());
                        }else{
                            // 남는 자리는 빈 값으로 채움
                            rowMap.put("name" + j, "");
                            rowMap.put("exon" + j, "");
                            rowMap.put("reference" + j, "");
                        }
                    }
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneEssentList.add(jo.get("rowMap").toString());
                }
                //System.out.println("hrd geneEssentList  =================> " + geneEssentList);
                reportDataSet.geneEssentList = new JSONArray(geneEssentList);
            }

            List<String> geneAddList =new ArrayList<>();
            var genesAdd = testInfo.genesAdditional();
            int genesAddRow = 3; // 한 행에 3개의 유전자 정보

            if(genesAdd.length >0){
                for (int i = 0; i < genesAdd.length; i += genesAddRow) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < genesAddRow; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < genesAdd.length) {
                            rowMap.put("name"+j, genesAdd[geneIndex].name());
                            rowMap.put("exon"+j, genesAdd[geneIndex].exon());
                            rowMap.put("reference"+j, genesAdd[geneIndex].reference());
                        }else{
                            // 남는 자리는 빈 값으로 채움
                            rowMap.put("name" + j, "");
                            rowMap.put("exon" + j, "");
                            rowMap.put("reference" + j, "");
                        }
                    }
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneAddList.add(jo.get("rowMap").toString());
                }
                //System.out.println("hrd geneAddList  =================> " + geneAddList);
                reportDataSet.geneAddList = new JSONArray(geneAddList);
            }

            template = null;
            dto.details(null);

            //Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
            //System.out.println("reportMap ==================================" + reportMap);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            if(img != null){
                mapParams.get("testDto").put("img",baos.toByteArray());
            }
            mapParams.get("testDto").put("inspector","문예솔");
            mapParams.get("testDto").put("reporter","이새미");
            mapParams.get("testDto").put("reviewer","허주영");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet singleToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.single.TestInfo testInfo = (com.gcgenome.lims.test.single.TestInfo) oTestInfo;
        com.greencross.lims.report.single.SingleGeneDto dto = (com.greencross.lims.report.single.SingleGeneDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            com.greencross.lims.report.single.SingleGeneDto.Report addendum = dto.addendum();
            com.greencross.lims.report.single.SingleGeneDto.Report report = dto.report();
            //com.greencross.lims.report.single.SingleGeneDto.Mlpa mlpaResult = dto.mlpaResult();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);
            Map<String, Object> addendumMap  = new HashMap<>();

            //System.out.println("addendumMap.isEmpty 분기이전 ==================================" + addendumMap.isEmpty());
            if (addendum != null) {
                addendumMap = reportMapSet(addendum.resultText(), addendum.reference(), addendum.omimDisease(), addendum.abbreviation(), addendum.interpretation());
            }
            addendumMap.put("isAddendum", addendumMap.isEmpty());
            //System.out.println("addendumMap.isEmpty 분기이후 ==================================" + addendumMap.isEmpty());
            addendumMap.put("geneIncidentalFindingsLength",com.gcgenome.lims.test.wes.TestWithSingleInfo.GENE_INCIDENTAL_FINDINGS.length);
            reportDataSet.addendumMap = addendumMap;

            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                reportDataSet.reportMap = reportMap;
            }

            com.greencross.lims.report.single.SingleGeneDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            if (testInfo.category() == testInfo.category().WITH_MLPA) {
                if (addendum != null) {
                    com.greencross.lims.report.single.SingleGeneDto.Variant[] aVariants = dto.addendum().variants();
                    List<String> variantsList2 = null;
                    if (aVariants != null) {
                        Variant[] variants2 = new Variant[aVariants.length];
                        for (int i = 0; i < aVariants.length; i++) {
                            variants2[i] = variantSet(aVariants[i].gene(), aVariants[i].dnaChange(), aVariants[i].predictedAa()
                                    , aVariants[i].zygosity(), aVariants[i].omim(), aVariants[i].inherit(), aVariants[i].clazz());
                        }
                        variantsList2 = variantList(variants2,"2");
                    } else {
                        variantsList2 = variantNullList("2");
                    }
                    reportDataSet.variantArr2 = new JSONArray(variantsList2);
                }
            }

            if (testInfo.category() == testInfo.category().WITH_MLPA){
                //mlpa 결과값 get을 위해 template 및 리소스설정
                SingleGeneTemplate template;
                PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
                Map<String, Object> mlpaResultMap = new HashMap<>();
                template = new SingleGeneTemplateKoKr(new SingleGeneResourceKoKr(testInfo, doc), testInfo, logoType);
                String sequencingResult = template.formatSequencingResult(dto);
                String mResult = template.formatMlpaResult(dto);
                mlpaResultMap.put("sequencingResult", sequencingResult);
                mlpaResultMap.put("mResult", mResult);
                reportDataSet.mlpaResultMap = mlpaResultMap;
            }


            //single limitations report 들여쓰기를 위한 처리부분
            var mlimit = ((com.gcgenome.lims.test.single.TestInfo) oTestInfo).limitations();

            if(mlimit.length >0) {
                int z=1;
                List<String> indentList =new ArrayList<>();

                for (String mData : mlimit) {
                    Map<String, Object> mrowMap = new HashMap<>();

                    mrowMap.put("num", String.valueOf(z) + ".");    //NUMBER
                    mrowMap.put("indent", mData);                   //limitations

                    JSONObject jo = new JSONObject();
                    jo.put("mrowMap", mrowMap);
                    indentList.add(jo.get("mrowMap").toString());
                    z++;
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            dto.addendum(null);
            dto.report(null);
            dto.mlpaResult(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");

            //System.out.println("testInfo.category() ==================================" + testInfo.category());
            //System.out.println("Category.WITH_MLPA ==================================" + testInfo.category().WITH_MLPA);

            if (testInfo.category() == testInfo.category().WITH_MLPA){
                mapParams.get("testDto").put("reporter","이새미");
                mapParams.get("testDto").put("reviewer","설창안");
            } else {
                mapParams.get("testDto").put("reporter","설창안");
                mapParams.get("testDto").put("reviewer","이청화");
            }
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    private ReportDataSet sangerToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.sanger.TestInfo testInfo = (com.gcgenome.lims.test.sanger.TestInfo) oTestInfo;
        com.greencross.lims.report.sanger.SangerDto dto = (com.greencross.lims.report.sanger.SangerDto) oDto;
        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            com.greencross.lims.report.sanger.SangerDto.Variant[] variants = dto.variants();
            List<String> variantsList = new ArrayList<>();
            if (variants != null) {
                String variantYn = "N";
                for (int i = 0; i < variants.length; i++) {
                    Map<String, Object> variantMap = new HashMap<>();
                    if(variants.length == 0) {
                        if(variants[0] == null) {break;}
                        else {if(variants[0].gene() == null || variants[0].gene() == "") {break;}}
                    }
                    variantYn = "Y";
                    variantMap.putAll(variantMapSet(variants[i].gene(),variants[i].dnaChange(),variants[i].predictedAa(),variants[i].zygosity()
                            ,"","",variants[i].clazz()));
                    variantMap.put("result", variants[i].result());
                    if(variants[i].img() != null){
                        variantMap.put("img", Base64.getEncoder().encodeToString(variants[i].img()));
                    }
                    JSONObject jo = new JSONObject();
                    jo.put("variantMap", variantMap);
                    variantsList.add(jo.get("variantMap").toString());
                }
                if(variantYn == "N") {
                    variantsList = variantNullList("");
                }
                reportDataSet.variantArr = new JSONArray(variantsList);
            }

            //sanger limitations report 들여쓰기를 위한 처리부분
            var mlimit = ((com.gcgenome.lims.test.sanger.TestInfo) oTestInfo).limitations();

            if(mlimit.length >0) {
                int z=1;
                List<String> indentList =new ArrayList<>();

                for (String mData : mlimit) {
                    Map<String, Object> mrowMap = new HashMap<>();

                    mrowMap.put("num", String.valueOf(z) + ".");    //NUMBER
                    mrowMap.put("indent", mData);                   //limitations

                    JSONObject jo = new JSONObject();
                    jo.put("mrowMap", mrowMap);
                    indentList.add(jo.get("mrowMap").toString());
                    z++;
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            dto.variants(null);
            //dto.interpretation(dataReplace(dto.interpretation()));

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","김경미");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet panelToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.panel.TestInfo testInfo = (com.gcgenome.lims.test.panel.TestInfo) oTestInfo;
        com.greencross.lims.report.panels.PanelDto dto = (com.greencross.lims.report.panels.PanelDto) oDto;
        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            com.greencross.lims.report.panels.PanelDto.Report addendum = dto.addendum();
            com.greencross.lims.report.panels.PanelDto.Report report = dto.report();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);
            //panel limitation 설정
            String  lblLimitations ="";
            if("KOKR".equals(testInfo.i18n())){
                if("G2200101".equals(testInfoMap.get("code")) || "G2200201".equals(testInfoMap.get("code")) ){
                    lblLimitations = "본 검사는 염기서열분석법으로 시행되었으며, 검사에 포함된 유전자들의 coding exon과 인접 intron 영역을 분석하고, single exon deletion/duplication, deep intronic mutation, repeat expansion, imprinting defect, genomic rearrangement를 포함한 copy number variant 검출은 제한적입니다. Target region이 capture되지 않았을 가능성도 있으며, homologous region이 존재하는 유전자 혹은 exon의 경우 변이 검출의 정확도가 떨어질 수 있습니다. Confirmatory Sanger sequencing은 자체 설정한 생물정보학적 분석 기준에 따라 생략할 수 있습니다. 검사에서 발견된 변이는 2015 ACMG/AMP guideline (Genet Med 2015;17:405-24)에 따라 \"pathogenic\", \"likely pathogenic\", \"uncertain significance\", \"likely benign\", \"benign\" 의 다섯가지 카테고리로 분류되며, \"likely benign\"과 \"benign\"에 해당하는 변이는 보고하지 않습니다. 관련 문헌과 데이터베이스의 추가적인 연구 결과에 따라 해당 변이의 분류가 변경될 수 있습니다.";
                } else if("N077".equals(testInfoMap.get("code")) || "N176".equals(testInfoMap.get("code")) ){
                    lblLimitations = "본 검사는 염기서열분석법으로 시행되었으며, 검사에 포함된 유전자들의 coding exon과 인접 intron 영역을 분석합니다. 그러나, single exon deletion/duplication, deep intronic mutation, repeat expansion, imprinting defect, genomic rearrangement, low-level mosaicism 및 염색체 레벨의 copy number variation 검출은 제한적입니다. 또한 Target region이 capture되지 않았을 가능성도 있으며, homologous region이 존재하는 유전자 혹은 exon의 경우 변이 검출의 정확도가 떨어질 수 있습니다. Confirmatory Sanger sequencing은 자체 설정한 생물정보학적 분석 기준에 따라 생략할 수 있습니다. 검사에서 발견된 변이는 2015 ACMG/AMP guideline (Genet Med 2015;17:405-24)에 따라 \"pathogenic\", \"likely pathogenic\", \"uncertain significance\", \"likely benign\", \"benign\"의 다섯가지 카테고리로 분류되며, \"likely benign\"과 \"benign\"에 해당하는 변이는 보고하지 않습니다. 관련 문헌과 데이터베이스의 추가적인 연구 결과에 따라 해당 변이의 분류가 변경될 수 있습니다.";
                } else {
                    lblLimitations = "본 검사는 2개 이상의 exon에 걸쳐서 발생한 large deletion/duplication은 대부분 검출 가능하나, single exon deletion/duplication, deep intronic mutation, repeat expansion, imprinting defect, genomic rearrangement, low-level mosaicism 및 염색체 레벨의 copy number variation 검출은 제한적입니다. Target region이 capture되지 않았을 가능성도 있으며, homologous region, GC-rich region, low coverage region이 존재하는 유전자 혹은 exon의 경우 변이 검출 정확도가 떨어질 수 있습니다.";
                }
            }else{
                lblLimitations = "This test is performed by NGS technique. The genes included in the test include the entire exon, " +
                        "but in some areas sequencing may not be sufficiently covered. In addition, if a highly homologous " +
                        "sequence exists, the sequencing of the base may not be accurate, and exonic deletion/duplication, " +
                        "regulatory or deep intronic region, repeat expansion, imprinting defect etc. may be difficult to " +
                        "detect. Genetic variation is divided into five categories, pathogenic variant (PV), likely pathogenic " +
                        "variant (LPV), variant of unknown significance (VUS), likely benign variant (LBV), and benign variant " +
                        "(BV), according to 2015 ACMG/AMP (Genet Med 2015;17:405-24). Likely benign variant (LBV) and Benign " +
                        "variant (BV) are not reported. However, the interpretation of the variation could be changed as " +
                        "additional evidence builds up after the results are reported.";
            }
            testInfoMap.put("lblLimitations", lblLimitations);

            Map<String, Object> addendumMap  = new HashMap<>();
            if (addendum != null) {
                addendumMap = reportMapSet(addendum.resultText(), addendum.reference(), addendum.omimDisease(), addendum.abbreviation(), addendum.interpretation());
            }
            addendumMap.put("isAddendum", addendumMap.isEmpty());
            //addendumMap.put("geneIncidentalFindingsLength",TestWithSingleInfo.GENE_INCIDENTAL_FINDINGS.length);
            reportDataSet.addendumMap = addendumMap;

            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                //System.out.println("reportMap ==================================" + reportMap);
                reportDataSet.reportMap = reportMap;
            }

            com.greencross.lims.report.panels.PanelDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            if (addendum != null) {
                com.greencross.lims.report.panels.PanelDto.Variant[] aVariants = dto.addendum().variants();
                List<String> variantsList2 = null;
                if (aVariants != null) {
                    Variant[] variants2 = new Variant[aVariants.length];
                    for (int i = 0; i < aVariants.length; i++) {
                        variants2[i] = variantSet(aVariants[i].gene(), aVariants[i].dnaChange(), aVariants[i].predictedAa()
                                , aVariants[i].zygosity(), aVariants[i].omim(), aVariants[i].inherit(), aVariants[i].clazz());
                    }
                    variantsList2 = variantList(variants2,"2");
                } else {
                    variantsList2 = variantNullList("2");
                }
                reportDataSet.variantArr2 = new JSONArray(variantsList2);
            }


            dto.addendum(null);
            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");

            if("G2200101".equals(testInfoMap.get("code")) || "G2200201".equals(testInfoMap.get("code")) ){
                mapParams.get("testDto").put("reporter","이새미");
                mapParams.get("testDto").put("reviewer","설창안");
            }else{
                mapParams.get("testDto").put("reporter","설창안");
                mapParams.get("testDto").put("reviewer","이청화");
            }
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet panelEnusToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.panel.TestInfo testInfo = (com.gcgenome.lims.test.panel.TestInfo) oTestInfo;
        com.greencross.lims.report.panel.enus.HereditaryEnUsDto dto = (com.greencross.lims.report.panel.enus.HereditaryEnUsDto) oDto;
        try {
            com.greencross.lims.report.panel.enus.HereditaryEnUsDto.Report report = dto.report();
            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            String breastInfo = "";
            String breastFeature = "";
            String limitations = "";
            String reference1 = "";
            String reference2 = "";
            String reference3 = "";
            String reference4 = "";


            com.greencross.lims.report.panel.enus.HereditaryEnUsDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for (int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            , variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2, "");
            } else {
                variantsList = variantNullList("");
            }
            reportDataSet.variantArr = new JSONArray(variantsList);

            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            //reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            mapParams.get("testDto").put("breastInfo",breastInfo);
            mapParams.get("testDto").put("breastFeature",breastFeature);
            mapParams.get("testDto").put("limitations",limitations);
            mapParams.get("testDto").put("reference1",reference1);
            mapParams.get("testDto").put("reference2",reference2);
            mapParams.get("testDto").put("reference3",reference3);
            mapParams.get("testDto").put("reference4",reference4);
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Map<String,Object> dataSetON001(com.gcgenome.lims.test.panel.TestInfo testInfo
            ,com.greencross.lims.report.panel.enus.HereditaryEnUsDto dto) {
        Map<String,Object> panelEnusMap = new HashMap<>();
        try {
            if (dto.report().variants() != null) {
                var genes = Arrays.stream(CancerTypeON001.values()).flatMap(type -> Arrays.stream(type.genes())).distinct().collect(Collectors.toList());
                Set<String> detected = new HashSet<>();
                Set<String> vus = new HashSet<>();
                for (HereditaryEnUsDto.Variant variant : dto.report().variants()) {
                    if (!"VUS".equalsIgnoreCase(variant.clazz())) detected.add(variant.gene());
                    if (!detected.contains(variant.gene())) vus.add(variant.gene());
                }
                //System.out.println("genes ==================================" + genes);
                List<String> diseaseList = new ArrayList<>();
                for (var gene : genes) {
                    Map<String, Object> diseaseMap = new HashMap<>();
                    //                    System.out.println("genes ==================================" + gene.symbol());
                    //                    System.out.println("genes ==================================" + ((GeneON001) gene).disease());
                    diseaseMap.put("gene", gene.symbol().toUpperCase());
                    diseaseMap.put("diseaseKey", ((GeneON001) gene).disease().toUpperCase());
                    String color = "#898989";
                    String value = "Not Detected";
                    if (detected.contains(gene.symbol())) {
                        color = "#AD1742";
                        value = "Detected";
                    } else if (vus.contains(gene.symbol())) {
                        color = "#0D3663";
                        value = "VUS";
                    }
                    diseaseMap.put("color", color);
                    diseaseMap.put("value", value);
                    JSONObject diseaseObj = new JSONObject();
                    diseaseObj.put("diseaseMap", diseaseMap);
                    diseaseList.add(diseaseObj.get("diseaseMap").toString());
                }
                //System.out.println("diseaseList ==================================" + diseaseList.toString());
                panelEnusMap.put("diseaseList",diseaseList);
                panelEnusMap.put("breastInfo",CancerTypeON001.BREAST.information());
                panelEnusMap.put("breastFeature",CancerTypeON001.BREAST.feature());
            }
            PDDocument doc = new PDDocument();
            HereditaryTemplateEnUsON001 template = new HereditaryTemplateEnUsON001(new HereditaryResourceEnUsON001(doc), testInfo, logoType);
            panelEnusMap.put("reference1",template.references()[0]);
            panelEnusMap.put("reference2",template.references()[1]);
            panelEnusMap.put("reference3",template.references()[2]);
            panelEnusMap.put("limitations",template.lblLimitations());
            doc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return panelEnusMap;
    }

    private Map<String,Object> dataSetON040(com.gcgenome.lims.test.panel.TestInfo testInfo
            ,com.greencross.lims.report.panel.enus.HereditaryEnUsDto dto) {
        Map<String,Object> panelEnusMap = new HashMap<>();
        try {
            PDDocument doc = new PDDocument();
            HereditaryTemplateEnUsON040 template = new HereditaryTemplateEnUsON040(new HereditaryResourceEnUsON040(doc), testInfo, logoType);
            if (dto.report().variants() != null) {
                List<String> diseaseList = new ArrayList<>();
                List<String> diseaseList2 = new ArrayList<>();
                List<String> diseaseList3 = new ArrayList<>();
                var types = Arrays.stream(CancerTypeON040.values()).distinct().collect(Collectors.toList());
                for(var type: types) {
                    //Map<String, Object> diseaseMap = new HashMap<>();
                    Set<Gene> detected =  new HashSet<>();
                    Set<Gene> vus =  new HashSet<>();
                    for(HereditaryEnUsDto.Variant variant: dto.report().variants()) {
                        for (Gene gene : type.genes()) {
                            if (gene.symbol().equals(variant.gene()) && !"VUS".equalsIgnoreCase(variant.clazz()))
                                detected.add(gene);
                            if (gene.symbol().equals(variant.gene()) && !detected.contains(gene)) vus.add(gene);

                        }
                    }
                    JSONObject diseaseObj = new JSONObject();
                    Map<String, Map<String, Object>> diseaseMap = geneON040(dto, type, detected, vus);
                    diseaseObj.put("genesMap", diseaseMap.get("genesMap"));
                    diseaseList.add(diseaseObj.get("genesMap").toString());
                    if("Detected".equals(diseaseMap.get("diseaseMap").get("value"))) {
                        diseaseObj.put("diseaseMap", diseaseMap.get("diseaseMap"));
                        diseaseList2.add(diseaseObj.get("diseaseMap").toString());
//                        System.out.println("cancer ==================================" + diseaseMap.get("diseaseMap").get("cancer"));
//                        System.out.println("value ==================================" + diseaseMap.get("diseaseMap").get("value"));
                    }
                    diseaseObj.put("cancerMap", diseaseMap.get("cancerMap"));
                    diseaseList3.add(diseaseObj.get("cancerMap").toString());
                }
                //System.out.println("diseaseList ==================================" + diseaseList.toString());
                panelEnusMap.put("diseaseList",diseaseList);
                panelEnusMap.put("diseaseList2",diseaseList2);
                panelEnusMap.put("diseaseList3",diseaseList3);
                panelEnusMap.put("breastInfo",CancerTypeON001.BREAST.information());
                panelEnusMap.put("breastFeature",CancerTypeON001.BREAST.feature());
            }
            panelEnusMap.put("reference1",template.references()[0]);
            panelEnusMap.put("reference2",template.references()[1]);
            panelEnusMap.put("reference3",template.references()[2]);
            panelEnusMap.put("reference4",template.references()[3]);
            panelEnusMap.put("limitations",template.lblLimitations());
            doc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return panelEnusMap;
    }

    private Map<String, Map<String, Object>> geneON040(HereditaryEnUsDto dto, CancerTypeON040 type, Set<Gene> detected, Set<Gene> vus){
        Map<String, Map<String, Object>> returnMap = new HashMap<>();
        try {
            Map<String, Object> cancerMap = new HashMap<>();
            Map<String, Object> genesMap = new HashMap<>();
            Map<String, Object> diseaseMap = new HashMap<>();
            String genes = "";
            String genesColor = "";
            int len = 0;
            for(Gene gene: type.genes()) {
                String color = "#484848";
                if(detected.contains(gene)) color = "#AD1742";
                else if(vus.contains(gene)) color = "#0D3663";
                genes += gene.symbol().toUpperCase();
                genesColor += color;
                if(len < type.genes().length) {
                    genes += ",";
                    genesColor += ",";
                }
            }

            String valueColor = "#898989";
            String value = "Not Detected";
            if(!detected.isEmpty()) {
                valueColor = "#AD1742";
                value = "Detected";
                diseaseMap.put("cancer",type.title().replace("\\n",""));
                diseaseMap.put("information",type.information());
                diseaseMap.put("feature",type.feature());
                diseaseMap.put("value",value);
            } else if(!vus.isEmpty()) {
                valueColor = "#0D3663";
                value = "VUS";
                diseaseMap.put("cancer",type.title().replace("\\n",""));
                diseaseMap.put("information",type.information());
                diseaseMap.put("feature",type.feature());
                diseaseMap.put("value",value);
            } else {
                diseaseMap.put("cancer","");
                diseaseMap.put("information","");
                diseaseMap.put("feature","");
                diseaseMap.put("value","");
            }
            cancerMap.put("cancer",type.title().replace("\\n",""));
            genesMap.put("cancer",type.title());
            genesMap.put("genes",genes);
            genesMap.put("genesColor",genesColor);
            genesMap.put("color",valueColor);
            genesMap.put("value",value);
            returnMap.put("cancerMap", cancerMap);
            returnMap.put("genesMap", genesMap);
            returnMap.put("diseaseMap", diseaseMap);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return returnMap;
    }

    interface Gene {
        String symbol();
    }

    @Getter
    @Accessors(fluent = true)
    private enum CancerTypeON001 {
        BREAST("Hereditary Breast and Ovarian Cancer","For breast cancer, 5% to 20% of cases are caused by a genetic variation that one has since birth. The major cause of most hereditary breast cancers is pathogenic variants of the BRCA1 and BRCA2 genes. When there is a pathogenic variant of these genes, a maximum of 80% of those women have breast cancer and a maximum of 40% of those women have ovarian cancer. However not all hereditary breast and ovarian cancer have BRCA1 or BRCA2 pathogenic variants. The incidence rate of breast cancer and ovarian cancer can increase due to pathogenic variants in other genes as well such as tumor suppressor genes and DNA repair genes.",
                "Hereditary breast cancers are usually autosomal dominant and associated with pathogenic variants of the BRCA1 and BRCA2 genes. BRCA1 and BRCA2, identified in 1994 and 1995, respectively, are considered to be one of the most important factors for the pathogenesis of breast cancers because the incidence risk of breast cancer is significantly increased with pathogenic variants of BRCA1 and BRCA2. BRCA1 and BRCA2 are located on the long arm of chromosome 17 and chromosome 13, respectively. In case of DNA damage, these genes, reacting with other proteins, play a role in repairing the damaged double strand DNA. If BRCA1 or BRCA2 is damaged, the DNA repair process is not properly performed, and therefore, the risk of cancer increases. Pathogenic variants of the BRCA genes are autosomal dominantly inherited and the same genetic disorders have a 50% probability of occurring in the patient’s offsprings and other family members. However, not all hereditary breast cancer have BRCA1 or BRCA2 pathogenic variants. Some tumor suppressor genes and DNA repair genes are also associated with increased risk of breast cancer. Pathogenic variants in the ATM, CDH1, CHEK2, NBN, NF1 and PALB2 genes increase breast cancer risk. Depending on the positive genetic results, breast cancer screening through MRI mammography is recommended for those in 30 to 40 years of age. Therefore, when a pathogenic variant is found in a patient, the patient's offsprings and family members in close relationships are recommended to have genetic testing.");
        private final String title;
        private final String information;
        private final String feature;
        private Gene[] genes = GeneON001.values();
        CancerTypeON001(String title, String information, String feature) {
            this.title = title;
            this.information = information;
            this.feature = feature;
        }
    }
    @Getter
    @Accessors(fluent = true)
    enum GeneON001 implements Gene {
        ATM("ATM", "Breast cancer, Ovarian cancer"),
        BARD1("BARD1", "Breast cancer"),
        BRCA1("BRCA1", "Breast cancer, Ovarian cancer"),
        BRCA2("BRCA2", "Breast cancer, Ovarian cancer"),
        BRIP1("BRIP1", "Ovarian cancer"),
        CDH1("CDH1", "Breast cancer"),
        CHEK2("CHEK2", "Breast cancer"),
        NBN("NBN", "Breast cancer"),
        NF1("NF1", "Breast cancer"),
        PALB2("PALB2", "Breast cancer"),
        PPM1D("PPM1D", "Breast cancer, Ovarian cancer"),
        PTEN("PTEN", "Breast cancer"),
        RAD51C("RAD51C", "Ovarian cancer"),
        STK11("STK11", "Breast cancer, Ovarian cancer"),
        TP53("TP53", "Breast cancer");
        private final String symbol;
        private final String disease;
        GeneON001(String name, String disease) {
            this.symbol = name;
            this.disease = disease;
        }
    }

    @Getter
    @Accessors(fluent = true)
    private enum CancerTypeON040 {
        BREAST("Breast","Breast cancer is a malignant tumor that may spread beyond the breast and threaten a patient’s life. Any cells of the breast may become cancer. In general, breast cancer may initially cause no symptoms. The most common symptom is a painless fixed lump in a breast or breast enlargement. 50% of breast cancer cases are located in the exterior part of the upper breast. Females can check their breasts through breast self-examination. Over 70% of patients with breast cancer discover their condition through a self-examination. The best time to examine your breasts is 1 week after the end of your menstrual period when your breasts are tender. If you had a hysterectomy or are in menopause, breast self-examination is recommended every month.",
                "Hereditary breast cancers are usually autosomal dominant and associated with pathogenic variants of the BRCA1 and BRCA2 genes. BRCA1 and BRCA2, identified in 1994 and 1995, respectively, are considered to be one of the most important factors for the pathogenesis of breast cancers because the incidence of breast cancer is significantly increased with pathogenic variants of BRCA1 and BRCA2. BRCA1 and BRCA2 are located on the long arm of chromosome 17 and chromosome 13, respectively. In case of DNA damage, these genes, reacting with other proteins, play a role in repairing the damaged double strand DNA. If BRCA1 or BRCA2 is damaged, the DNA repair process is not properly performed, and therefore, the risk of cancer increases. Pathogenic variants of the BRCA genes are autosomal dominantly inherited and the same genetic disorders have a 50% probability of occurring in the patient’s offsprings and other family members. However, not all hereditary breast cancer have BRCA1 or BRCA2 pathogenic variants. Some tumor suppressor genes and DNA repair genes are also associated with increased risk of breast cancer. Pathogenic variants in the ATM, CDH1, CHEK2, NBN, NF1 and PALB2 genes increase breast cancer risk. Depending on the positive genetic results, breast cancer screening through MRI mammography is recommended for those in 30 to 40 years of age. Therefore, when a pathogenic variant is found in a patient, the patient's offsprings and family members in close relationships are recommended to have genetic testing.",
                GeneON040.ATM, GeneON040.BARD1, GeneON040.BRCA1, GeneON040.BRCA2, GeneON040.BRIP1, GeneON040.CDH1, GeneON040.CHEK2, GeneON040.NBN, GeneON040.NF1, GeneON040.PALB2, GeneON040.PPM1D, GeneON040.PTEN, GeneON040.RAD51C, GeneON040.STK11, GeneON040.TP53),
        OVARY("Ovary",
                "Ovarian cancer is a cancer that forms in an ovary. Ovarian cancer is largely divided into epithelial ovarian cancer, germ cell tumor, and sex cord stromal tumor, depending on the tissue where the tumor develops. Epithelial ovarian cancer means cancer started in epithelial cells on the surface of the ovary. Over 90% of malignant tumors of the ovary are epithelial. Common signs and symptoms of epithelial ovarian cancer include stomachache, abdominal distention, abdominal swelling, intra-abdominal lump, abnormal vaginal bleeding, frequent urination, dysuria, abnormal vaginal discharge, nausea, vomiting, constipation, and backache.",
                "Hereditary ovarian cancers are usually autosomal dominant and associated with pathogenic variants of the BRCA1 and BRCA2 genes. BRCA1 and BRCA2, identified in 1994 and 1995, respectively, are considered to be one of the most important factors for the pathogenesis of ovarian cancers because the incidence risk of breast cancer is significantly increased with pathogenic variants of BRCA1 and BRCA2. BRCA1 and BRCA2 are located on the long arm of chromosome 17 and chromosome 13, respectively. In case of DNA damage, these genes, reacting with other proteins, play a role in repairing the damaged double strand DNA. If BRCA1 or BRCA2 is damaged, the DNA repair process is not properly performed, and therefore, the risk of cancer increases. Pathogenic variants of the BRCA genes are autosomal dominantly inherited and the same genetic disorders have a 50% probability of occurring in the patient’s offsprings. However, not all hereditary ovarian cancer have BRCA1 or BRCA2 pathogenic variants. Pathogenic variants in the BRIP1 and RAD51C genes also increase the risk of ovarian cancer. If pathogenic variants are detected in these genes, counseling for prophylactic ovarian resection is required between 45 and 50 years of age based on the family history of ovarian cancer. Therefore, when a pathogenic variant is found in a patient, the patient’s offsprings and family members in close relationships are recommended to have genetic testing.",
                GeneON040.BRCA1, GeneON040.BRCA2, GeneON040.BRIP1, GeneON040.DICER1, GeneON040.EPCAM, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.PALB2, GeneON040.PMS2, GeneON040.PPM1D, GeneON040.RAD51C, GeneON040.RAD51D, GeneON040.STK11, GeneON040.TP53),
        UTERINE("Uterine",
                "The uterus is part of the female reproductive system. It is where a baby grows and develops during pregnancy. There are two main types of cancer in the uterus such as endometrial carcinoma and uterine sarcoma. Endometrial carcinoma commonly starts in the endometrium and is often found before it has spread beyond the uterus. The most common symptom of endometrial carcinoma is abnormal vaginal bleeding. However, uterine sarcoma starts in connective tissue of the uterus. It is rare and hard to treat compared to the endometrial carcinoma.",
                "Hereditary endometrial cancer is strongly related to Lynch syndrome. Lynch syndrome is an inherieted cancer syndrom caused by the pathogenic variant in the MLH1, MSH2 and MSH6 genes, and it is inherited as autosomal dominant manner. In Lynch syndrome, endometrial cancer can be found about 10-20 years earlier. The MLH1 gene is located in the short arm of chromosome 3, and MSH2 and MSH6 genes are located in the short arm of chromosome 2. MLH1, MSH2 and MSH6 genes are involved in the correction of wrong replication of DNA, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated, which makes cancer cells. The other inherieted cancer syndrom, Li-Fraumeni syndrome caused by the pathogenic variant in the TP53 can increase the risk of uterine sarcoma.",
                GeneON040.EPCAM, GeneON040.FH, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.PMS2, GeneON040.PTEN, GeneON040.STK11, GeneON040.TP53),
        PROSTATE("Prostate",
                "Prostate cancer is a medical condition in which the cells of the prostate divide and grow abnormally and consequently become a malignant tumor. The tumor may invade nearby tissues without being confined to the prostate or may spread to other organs through blood vessels or lymphatic vessels. Prostate cancer may initially cause no symptoms. In later stages, patients experience a variety of urinary problems (nocturia, frequent urination, urinary hesitancy, etc.). Symptoms of more advanced prostate cancer include hydronephrosis (the swelling of a kidney due to the blockage of the ureter), renal failure, bone pain due to metastasis (including backache and sciatic neuralgia), and distal femur or spinal fractures.",
                "Hereditary prostate cancer is associated with the pathogenic variants of MLH1, MSH2, MSH6, PMS2, and homologous recombination genes. MLH1, MSH2, MSH6, and PMS2 are associated with Lynch syndrome, the inherited cancer syndrome. The risk of prostate cancer in patients with the pathogenic variants of these genes is about 5-16%. The homologous recombination genes, BRCA1, BRCA2, ATM, PALB2, and CHEK2 are involved in the double-stranded DNA repair process. If there is an abnormality in these gene functions, there is a problem in the DNA repair process, and the risk of cancer increases. If pathogenic variants are detected in these genes, prostate cancer can develop at a relatively early age, under the age of 55, so early screening for prostate cancer is required from the age of 45.",
                GeneON040.ATM, GeneON040.BRCA1, GeneON040.BRCA2, GeneON040.CHEK2, GeneON040.HOXB13, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.NBN, GeneON040.PALB2, GeneON040.PMS2, GeneON040.TP53),
        STOMACH("Stomach",
                "Gastric cancer (stomach cancer) is a malignant tumor that develops in the stomach. Early symptoms may include indigestion, heartburn, upper abdominal pain or discomfort, nausea, weight loss, loss of appetite, and fatigue. In the case of advanced gastric cancer, the patient may experience vomiting because the part between the stomach and the duodenum can be narrow or blocked. Other signs may include hematemesis, melena, abdominal mass, and hepatomegaly. However, many patients with early gastric cancer do not experience any symptoms and find their condition by accident. Therefore, it is important to undergo gastroscopy on a regular basis.",
                "Certain genetic syndrome may increase the risk of gastric cancer. These include Hereditary diffuse gastric cancer and Lynch syndrome. Hereditary diffuse gastric cancer(HDGC) is associated with pathogenic variants in the CDH1 gene and inherited in an autosomal dominant manner. The average age of onset of HDGC is 38 years. Most of the individuals with CDH1 gene pathogenic variant develop cancer before age 40. The estimated cumulative risk of gastric cancer by age 80 years is 70% for men and 56% for women. MLH1, MSH2, and MSH6 genes associated with Lynch syndrome are involved in the repair system of DNA replication error, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated, which becomes cancer. Pathogenic variants of these genes are inherited autosomal dominantly. The risk of gastric cancer in patients with the pathogenic variants of these genes is about 8~16%.",
                GeneON040.APC, GeneON040.BMPR1A, GeneON040.CDH1, GeneON040.EPCAM, GeneON040.KIT, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.PMS2, GeneON040.SMAD4, GeneON040.STK11),
        COLORECTAL("Colorectal",
                "Patients with early-stage colorectal cancer generally do not experience any symptoms. Colorectal cancer can be advanced when symptoms appear. Common signs and symptoms of colorectal cancer are bowel habit change, diarrhea, constipation, rectal tenesmus, blood in the stool, mucous stool, stomachache, abdominal distention, fatigue, loss of appetite, indigestion, and abdominal mass. In the advanced stage, the recurrence rate is increased after surgery compared to the early stage.  Patients should get regular check-ups proactively for 5 years after treatment.",
                "There are several types of hereditary cancer syndromes that increase the risk of colorectal cancer. Lynch syndrome, also known as hereditary non-polyposis colorectal cancer, is caused by a pathogenic variant in the MLH1, MSH2, and MSH6 genes. MLH1, MSH2, and MSH6 genes are involved in the repair system of DNA replication error, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated. It is known that 50% of pathogenic variants associated with Lynch syndrome are found in MLH1 and 40% and 7-10% are found in MSH2 and MSH6, respectively. Pathogenic variants of these genes are autosomal dominantly inherited and have a 50% probability of inheritance in the patient’s offspings. Polyposis syndromes are a group of cancer syndromes that cause multiple colorectal polyps. The APC gene, a tumor suppressor gene is associated with familial adenomatous polyposis (FAP). A pathogenic variant of the APC can induce an overgrowth of cells and generates polyps in the large intestine. If one has a pathogenic variant of the APC gene, the rate of colorectal cancer occurrence is almost 100%. Pathogenic variants of the APC gene are found in 90% of FAP patients. It is inherited in an autosomal dominant manner. Therefore, when a pathogenic variant is found in a patient, the patient’s offspings and family members are recommended to have genetic testing. Other genes that cause polyposis syndrome, are MUTYH, BMPR1A, and SMAD4. These genes are inherited in an autosomal recessive manner.",
                GeneON040.APC, GeneON040.BLM, GeneON040.BMPR1A, GeneON040.CDH1, GeneON040.CHEK2, GeneON040.EPCAM, GeneON040.KIT, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.MUTYH, GeneON040.PMS1, GeneON040.PMS2, GeneON040.PTEN, GeneON040.SMAD4, GeneON040.STK11, GeneON040.TP53),
        LUNG_AND_PLEURA("Lung and Pleura",
                "Lung cancer is divided into non-small cell lung and small cell lung cancer. Small cell lung cancer is known to be more aggressive. In many cases, lung cancer has already spread to other organs or the other lung through lymphatic vessels or blood vessels when the cancer is found. Lung cancer has a high risk of recurrence and metastasis. As a result, there is a high risk of death. Therefore, prevention is the most important. Patients with lung cancer should manage their health constantly even after treatment.",
                "EGFR is one of the well-known genes that increase the risk of lung cancer. EGFR protein functions in the cell growth. The pathogenic variant in the EGFR gene may be associated with dysregulation of cell growth, which can cause cancer. EGFR-positive lung cancer represents about 30-40% in Asia and 10-15% in the United States and Europe and generally appears in the adenocarcinoma subtype of non-small cell lung cancer. The pathogenic variants of the BAP1 and DICER1 genes are also associated with lung cancer.",
                GeneON040.BAP1, GeneON040.DICER1, GeneON040.EGFR),
        SMALL_INTESTINES("Small Intestines",
                "The small intestine is a part of the digestive system, carries digested food between the stomach and the large intestine. Small intestine cancer is a rare type of cancer. Blood in the stool is a common symptom. Sometimes cancer can block the intestine, causing crampy abdominal pain and vomiting. Also, unexplained weight loss can occur.",
                "Certain genetic polyposis syndromes and hereditary cancer syndromes are associated with increased risks for small intestine cancer. These include Peutz-Jeghers syndrome and Lynch syndrome. Peutz-Jeghers syndrome is associated with pathogenic variants in the STK11 gene.This disease is inherited in an autosomal dominant manner. This disease forms gastrointestinal hamartoma and is characterized by pigmentation in the mucous membranes. Gastrointestinal hamartoma is most common in the small intestine (78%), but also occurs in the stomach (38%) and large intestine (20-40%). MLH1, MSH2, and MSH6 genes associated with Lynch syndrome are involved in the repair system of DNA replication error, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated, which becomes cancer. Pathogenic variants of these genes are inherited autosomal dominantly. Individuals with MLH1 or MSH2 pathogenic variants have an increased risk of small intestine cancer.",
                GeneON040.KIT, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.SDHB, GeneON040.SDHC, GeneON040.SDHD, GeneON040.STK11),
        ESOPHAGUS("Esophagus",
                "Esophageal cancer is divided into cervical esophageal cancer, thoracic esophageal cancer, and gastroesophageal junction cancer, depending on the location of the lesion. One of the most common symptom is difficulty in swallowing. In the case of advanced esophageal cancer, patients commonly experience weight loss due to undernutrition. Patients may suffer pain or not.",
                "Certain genetic syndromes increase the risk of esophageal cancer. These include Fanconi anemia and tylosis with esophageal cancer. Fanconi anemia is associated with pathogenic variant of FANCA. The pathogenic variant of RHBDF2  causes tylosis with esophageal cancer. Ile186Thr, Pro189Leu, and Asp188Asn are well known to be related to esophageal cancer.",
                GeneON040.FANCA, GeneON040.FANCB, GeneON040.FANCC, GeneON040.FANCD2, GeneON040.FANCE, GeneON040.FANCF, GeneON040.FANCG, GeneON040.FANCI, GeneON040.FANCL, GeneON040.FANCM, GeneON040.RHBDF2),
        URINARY_TRACT_AND_BLADDER("Urinary Tract and Bladder",
                "Bladder cancer is mostly epithelial tumors arising from epithelial cells. Depending on the progression, bladder cancer is also divided into non-muscular bladder cancer, which is limited to the bladder mucosa or the lower mucous membrane, and myofascial bladder cancer and metastatic bladder cancer in which bladder cancer invaded the muscle layer. One of the most common symptoms of bladder cancer is visually identifiable blood in the urine without pain. Other signs and symptoms include frequent urination, pain with urination, and urinary incontinence. When bladder cancer has been already advanced, patients may experience weight loss and other symptoms in the metastasis site such as bone pain resulting from bone metastasis. Patients with advanced bladder cancer may find a lump in the lower abdomen or have flank pain due to hydronephrosis.",
                "Bladder cancer risk is increased in individuals with Lynch syndrome, hereditary cancer syndrome. MLH1, MSH2, and MSH6 genes associated with lynch syndrome are involved in the repair system of DNA replication error, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated, which becomes cancer. The inheritance of pathogenic variants of these genes is in autosomal dominant manner. The risk of bladder cancers in individuals with an MLH1 or MSH2 pathogenic variant is 1%-4%.",
                GeneON040.HRAS, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6),
        PANCREAS("Pancreas",
                "The pancreas, which is located behind the stomach and connected to the duodenum, secretes digestive enzymes and hormones. Insulin and glucagon, involved in blood sugar control, are also secreted from the pancreas. Tumors mainly develop in exocrine cells. Pancreatic cancer usually has poor prognosis after treatment. The most common symptoms of pancreatic cancer include stomachache, backache and weight loss. It may be accompanied by jaundice or indigestion and diabetes may occur or worsen.",
                "Certain cancer-related genetic syndromes increase the risk for pancreatic cancer. These include Peutz-Jeghers syndrome, Lynch syndrome, and hereditary breast-ovarian cancer syndrome. MLH1, MSH2, and MSH6 genes associated with Lynch syndrome are involved in the repair system of DNA replication error, and when they have a pathogenic variant, errors occurring during DNA replication are accumulated, which becomes cancer. Pathogenic variants of these genes are inherited autosomal dominantly. BRCA1, BRCA2, and other homologous recombination repair genes are also related to pancreatic cancer. If these genes are damaged, the DNA repair process is not properly performed, and therefore, the risk of cancer increases. The pathogenic variant of the CDNKN2A gene that causes familial malignant melanoma syndrome may increase the risk of pancreatic cancer.",
                GeneON040.APC, GeneON040.ATM, GeneON040.BMPR1A, GeneON040.BRCA1, GeneON040.BRCA2, GeneON040.CDK4, GeneON040.CDKN2A, GeneON040.EPCAM, GeneON040.MEN1, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.NF1, GeneON040.PALB2, GeneON040.PMS2, GeneON040.SMAD4, GeneON040.STK11, GeneON040.TP53, GeneON040.VHL),
        KIDNEYS("Kidneys",
                "Kidney cancer is classified into renal pelvic cancer and renal cell cancer, depending on the location of the lesion. In general, kidney cancer refers to renal cell cancer. 85-90% of tumors arising from the kidneys are renal cell cancer. In many cases, kidney cancer does not cause any symptoms. As kidney cancer becomes more advanced or spreads to other organs, it results in flank pain, blood in the urine, and a mass (or a lump) in the flank or the upper abdomen. Only 10-15% of cases experience all these symptoms. Other signs and symptoms include weight loss, fatigue, loss of appetite, and fever.",
                "Certain genetic syndromes increase the risk of kidney cancer. These are called hereditary renal cell carcinoma (HRCC), such as von Hippel-Lindau disease (VHL), hereditary leiomyomatosis and renal cell cancer (HLRCC), Birt-Hogg-Dubé syndrome (BHD), hereditary papillary renal cancer (HPRC). VHL is associated with a pathogenic variant of the VHL gene, which is the tumor suppressor gene. It is inherited in an autosomal dominant manner. HLRCC, BHD, and HPRC are associated with pathogenic variants of the FH gene, FLCN gene, and MET gene, respectively. They are inherited autosomal dominantly.",
                GeneON040.BAP1, GeneON040.BUB1B, GeneON040.CEP57, GeneON040.DICER1, GeneON040.DIS3L2, GeneON040.FH, GeneON040.FLCN, GeneON040.MET, GeneON040.PTEN, GeneON040.SDHB, GeneON040.SDHC, GeneON040.SDHD, GeneON040.SMARCB1, GeneON040.TSC1, GeneON040.TSC2, GeneON040.VHL, GeneON040.WT1),
        CERVIX("Cervix",
                "The cervix is the narrow lower part of the uterus and is connected to the vagina. Cervical cancer accounts for 3.4% of female-specific cancers in 2014. 20% of cervical cancer cases occur in young women in their 20s or 30s. Females should pay attention to this disease at young ages. Signs and symptoms of cervical cancer include vaginal bleeding, an increase in vaginal discharge, pelvic pain, backache, and weight loss.",
                "The hereditary cervical cancer is associated with Peutz-Jeghers Syndrome. Peutz-Jeghers syndrome is caused by pathogenic variants that occur in the STK11 gene. This disease is inherited in an autosomal dominant manner. The risk for cervical cancer with Peutz-Jeghers syndrome is about 10%.",
                GeneON040.STK11),
        SKIN("Skin",
                "Skin cancer often develops on the skin exposed to the sun. The three main types of skin cancer are basal cell carcinoma, melanoma, and squamous cell carcinoma. These three types are associated with, at least in part, long-term sun exposure. Basal cell carcinoma usually occurs in sun-exposed areas of your body, as a pearly or waxy bump. Squamous cell carcinoma occurs on sun-exposed areas of your body as a firm, red nodule. Melanoma can develop anywhere on your body. Its major signs are a large brownish spot with darker speckles and a mole that changes in color, size or feel or that bleeds.",
                "Many genetic factors can increase the risk of developing melanoma and other skin cancers. The major germline tumor suppressor gene associated with melanoma is CDKN2A. The pathogenic variants in CDKN2A have been estimated to account for 35% to 40% of all familial melanomas. Germline pathogenic variants in several other genes, including CDK4, and BAP1 have also been found to be associated with melanoma.",
                GeneON040.BAP1, GeneON040.CDK4, GeneON040.CDKN2A, GeneON040.DDB2, GeneON040.ERCC2, GeneON040.ERCC3, GeneON040.ERCC4, GeneON040.ERCC5, GeneON040.NF2, GeneON040.PTEN, GeneON040.TP53, GeneON040.XPA, GeneON040.XPC),
        BONE("Bone",
                "Bone cancer can begin in any bone in the body, but it most commonly affects the pelvis or the long bones in the arms and legs. In general, benign bone tumor is more common than malignant tumor. There are three major types of bone cancer such as osteosarcoma, Ewing's sarcoma, and chondrosarcoma. Osteosarcoma often forms around your knee and upper arm. Teens and young adults are most likely to get it, but another form of osteosarcoma is common in adults who have Paget's disease of bone. Ewing's sarcoma usually occurs in people between the ages of 5 and 20. The ribs, pelvis, leg, and upper arm are the most common sites of involvement. It can also develop in the soft tissue around your bones. Chondrosarcoma occurs most often in people between ages 40 and 70. The hip, pelvis, leg, arm, and shoulder are common sites of involvement.",
                "Li-Fraumeni syndrome can increase the risk of developing bone cancer. It is caused by the pathogenic variant of the TP53 gene. The TP53 gene is a representative anti-oncogene and is located in the short arm of chromosome 17.  Osteosarcomas account for 3%-16% of LFS cancers and typically occur before the age of 30 years. EXT1 and EXT2 genes form the protein that is an essential factor in a signal transduction cascade for the regulation of chondrocyte differentiation, ossification, and apoptosis. The pathogenic variants of these genes may cause chondrosarcoma.",
                GeneON040.EXT1, GeneON040.EXT2, GeneON040.RECQL4, GeneON040.TP53),
        THYROID_GLAND("Thyroid Gland",
                "The thyroid is a butterfly-shaped endocrine organ located below the thyroid cartilage that protrudes in the front of the neck. The thyroid is involved in metabolism by producing and storing the thyroid hormones that regulate body temperature, metabolism, and growth. Lumps that develop in the thyroid are called thyroid nodules. 5-10% of these nodules are found to be cancerous. Unlike benign nodules, thyroid cancer increases in size and invades the surrounding tissues or may cause lymph node metastases or remote metastasis. In many cases, patients with thyroid cancer do not experience any symptoms. In the case of advanced cancer, the patient may find a mass in the neck and the tumor may invade the nerves of the vocal cords, which causes vocal changes. If the tumor grows larger, the patient may experience difficulty swallowing or shortness of breath.",
                "About 20% of medullary thyroid cancer is hereditary. The cause is a pathogenic variant of the RET gene, and it is inherited in an autosomal dominant manner. If the patient has a pathogenic variant of the RET gene, medullary thyroid cancer occurs in almost 100% of cases. The RET gene is a proto-oncogene located in the long arm of chromosome 10. Also, the pathogenic variant of the MEN1 gene may cause thyroid adenoma. There has been a report that thyroid disease occurs in more than 25% of people who have a MEN1 variant.",
                GeneON040.APC, GeneON040.CHEK2, GeneON040.DICER1, GeneON040.MEN1, GeneON040.PRKAR1A, GeneON040.PTEN, GeneON040.RET, GeneON040.TP53),
        LIVER("Liver",
                "The liver is a significant organ responsible for various metabolic activities including vitamins, minerals, hormones, and detoxification as well as the three major nutrients such as carbohydrate, protein, and fat. A malignant tumor originating in liver cells is called liver cancer. Liver cancer is associated with upper abdominal pain, lump, abdominal distention, weight loss, excessive fatigue, indigestion, etc. However, you must be careful because you may have late onset of symptoms of liver lesion. You can expect good prognosis if treated early. Liver diseases such as hepatitis or cirrhosis increase the risk of recurrence and metastasis to your bones or lungs.",
                "There is some hereditary syndrome related to liver cancer. Familial adenomatous polyposis (FAP) is associated with increased risk of liver cancer, which is cause by pathogenic variants of APC. A pathogenic variant of the APC gene is associated with dysregulation of cell growth. The risk for hepatoblastoma in FAP is 750 to 7500 times higher than in the general population and the lifetime risk is estimated at 1.6%. The majority of hepatoblastomas occur before age three years.",
                GeneON040.APC, GeneON040.HNF1A),
        SOFT_TISSUE("Soft Tissue",
                "Soft tissue sarcomas are a group of rare cancers affecting the tissues that connect, support and surround other body structures and organs. Tissues that can be affected by soft tissue sarcomas include fat, muscle, blood vessels, deep skin tissues, tendons and ligaments. Soft tissue sarcomas can develop in almost any part of the body, including the legs, arms and tummy (abdomen).",
                "The pathogenic variant in the RB1 gene results in the loss of cell proliferation inhibitory function and causes retinoblastoma. Retinoblastoma can be caused by the loss of heterozygosity of the RB1 gene. Patients with retinoblastoma have an increased risk of soft-tissue sarcomas. Also, Werner syndrome patients have an increased risk of soft tissue sarcoma, which is associated with pathogenic variants of WRN.",
                GeneON040.RB1, GeneON040.WRN),
        MISCELLANEOUS_ENDOCRINE_GLANDS("Miscellaneous\\n  Endocrine Glands",
                "Miscellaneous endocrine tumors are developed in endocrine glands or in cells that produce hormones. These include adrenal cortical tumors, parathyroidoma, and paraganglioma. Because endocrine tumors come from cells that make hormones, the tumors themselves can begin to make hormones. This upsets the delicate hormonal balance that keeps the body working properly.",
                "Certain hereditary cancer syndromes are associated with increased risks for endocrine tumors. These include multiple endocrine neoplasias and hereditary paraganglioma pheochromocytoma syndrome. Multiple endocrine neoplasia type 1 is a tumor syndrome that develops tumors in parathyroid glands, pancreatic nerve endocrine system, anterior pituitary, and skin. It is associated with a pathogenic variant of the MEN1 gene. Multiple endocrine neoplasia type 1 is inherited in an autosomal dominant manner with the incidence of 2-20 in 100,000 population. Hereditary paraganglioma-pheochromocytoma syndrome is related to the pathogenic variants of SDHD, SDHC, SDHB, and SDHAF2 genes. Although the disease is inherited in an autosomal recessive manner, its expressivity differs according to the gene, age, and location of tumors. Tumors of patients with SDHB pathogenic variants have a high risk of malignant transformation.",
                GeneON040.CDC73, GeneON040.FH, GeneON040.MAX, GeneON040.MEN1, GeneON040.RET, GeneON040.SDHAF2, GeneON040.SDHB, GeneON040.SDHC, GeneON040.SDHD, GeneON040.TMEM127, GeneON040.VHL),
        BLOOD("Blood",
                "Blood cell cancers affect blood cells and bone marrow, the spongy tissue inside your bones where blood cells are made. These cancers change the way blood cells behave and how well they work. There are three major types of blood cell cancer such as leukemia, lymphoma, and myeloma. Leukemia is a cancer of white blood cells or cells that become white blood cells. Lymphoma is a cancer of the lymphatic system, particularly lymph nodes. Myeloma is a cancer of the plasma cells, which are lymphocytes that make antibodies to protect against infections. These cancers cause your bone marrow and lymphatic system to make blood cells that don't work as well as they should. Major symptoms include fever, chills, fatigue, weakness, weight loss, bone, joint pain, and anemia.",
                "There are some germline variants related to blood cancer. 212delC in the CEBPA gene is detected in Acute Myeloid Leukemia patients. Also, the genetic abnormality of GATA2 and RUNX1 is associated with leukemia. The variants of PRF1 are detected in familial lymphoma patients.",
                GeneON040.CEBPA, GeneON040.GATA2, GeneON040.PRF1, GeneON040.RUNX1, GeneON040.SBDS),
        HEAD_AND_NECK("Head and Neck",
                "Head and neck cancer refers to any malignant tumor that develops in the face, nose, neck, oral cavity, larynx, pharynx, salivary glands, and thyroid, except the brain and eyes. Cancer that develops in the oral cavity, the larynx, and the pharynx is called oral cancer, laryngeal cancer, and pharyngeal cancer, respectively. Pharyngeal cancer is classified into nasopharyngeal cancer, oropharyngeal cancer, and hypopharyngeal cancer, depending on the location of the lesion. Thyroid cancer can be included in head and neck cancer. Signs and symptoms vary depending on the location of the lesion. However, common symptoms include voice changes, difficulty swallowing, shortness of breath, and foreign body sensation in the neck, since the relevant organs are involved in speaking, breathing, and swallowing.",
                "Certain genetic syndromes increase the risk of head and neck cancer. These include Fanconi anemia which is caused by the pathogenic variant of FANCA, FANCC, and FANCG. Head and neck squamous cell carcinomas (HNSCCs) are the most common solid tumor in individuals with Fanconi anemia. The incidence is 500 to 700-fold higher than in the general population. Also, HNSCC with Fanconi anemia occurs at an earlier age (20-40 years) than in the general population.",
                GeneON040.CDK4, GeneON040.CYLD, GeneON040.FANCA, GeneON040.FANCB, GeneON040.FANCC, GeneON040.FANCD2, GeneON040.FANCE, GeneON040.FANCF, GeneON040.FANCG, GeneON040.FANCI, GeneON040.FANCL, GeneON040.FANCM, GeneON040.SLX4),
        CENTRAL_NERVOUS_SYSTEM("Central Nervous System",
                "Tumors in the brain and spinal cord are called central nervous system (CNS) tumors. A CNS tumor can be either cancerous or benign, and both types can potentially be dangerous. A CNS tumor is especially problematic because a person’s thought processes and movements may be affected and, the tissues around the tumor are often vital to the body’s functioning. Symptoms are not the same for everyone. They depend on where a tumor is and how large it is.",
                "Several genetic tumor syndromes have been associated central nervous system (CNS) tumors. These include Li-Fraumeni syndrome, neurofibromatosis, and Turcot syndrome. Li-Fraumeni syndrome is caused by pathogenic variants of the TP53 gene. Central nervous system tumors account for 9%-14% of Li-Fraumeni syndrome cancers. Neurofibromatosis is associated with the NF1 or NF2 genesurcot syndrome is a historical term used to describe individuals presenting with colorectal cancer or one or more colorectal adenomas in addition to tumors of the central nervous system. Pathogenic variants in the APC, MLH1, MSH2, MSH6, and PMS2 may increase the risk of CNS tumors.",
                GeneON040.AIP, GeneON040.APC, GeneON040.CDKN1C, GeneON040.CDKN2A, GeneON040.DICER1, GeneON040.GPC3, GeneON040.MLH1, GeneON040.MSH2, GeneON040.MSH6, GeneON040.NBN, GeneON040.NF2, GeneON040.PMS2, GeneON040.PRKAR1A,
                GeneON040.PTCH1, GeneON040.PTEN, GeneON040.SMARCA4, GeneON040.SMARCB1, GeneON040.SUFU, GeneON040.TP53, GeneON040.TSC2),
        PERIPHERAL_NERVOUS_SYSTEM("Peripheral Nervous\\n  System",
                "Peripheral nerve tumors are growths in or near the strands of tissue (nerves) that transmit signals from your brain. Peripheral nerve tumors can occur anywhere in the body. The major symptoms of peripheral nerve tumors develop from direct effects on the main nerve or from the tumor pressing on nearby nerves, blood vessels, or tissues. The symptoms vary depending on the location of the tumors. They include swelling or a lump under the skin, pain, tingling, or numbness.",
                "Neurofibromatosis type 1 is the most frequent of the inherited genetic syndromes resulting in peripheral nerve tumors. Neurofibromatosis type 1 is caused by the pathogenic variants of the NF1 gene. NF1 is inherited in an autosomal dominant manner. Also, neurofibromatosis type II is well known hereditary peripheral nerve tumor. Neurofibromatosis type II is caused by a pathogenic variant that occurs in the NF2 gene and is inherited in an autosomal dominant manner. This gene plays the role of a tumor suppressor gene that inhibits the occurrence of certain tumors.",
                GeneON040.ALK, GeneON040.EZH2, GeneON040.FH, GeneON040.NF1, GeneON040.NF2, GeneON040.NSD1, GeneON040.PHOX2B, GeneON040.SDHAF2, GeneON040.SDHB);
        private final String title;
        private final String information;
        private final String feature;
        private Gene[] genes;
        CancerTypeON040(String title, String information, String feature, Gene... genes) {
            this.title = title;
            this.information = information;
            this.feature = feature;
            this.genes = genes;
        }
    }
    @Getter
    @Accessors(fluent = true)
    enum GeneON040 implements Gene {
        AIP, ALK, APC, ATM, BAP1, BARD1, BLM, BMPR1A, BRCA1, BRCA2, BRIP1, BUB1B, CDC73, CDH1, CDK4, CDKN1C, CDKN2A, CEBPA, CEP57, CHEK2, CYLD, DDB2, DICER1, DIS3L2, EGFR, EPCAM,
        ERCC2, ERCC3, ERCC4, ERCC5, EXT1, EXT2, EZH2, FANCA, FANCB,
        FANCC, FANCD2, FANCE, FANCF, FANCG, FANCI, FANCL, FANCM, FH, FLCN, GATA2, GPC3, HNF1A, HOXB13, HRAS, KIT, MAX, MEN1, MET, MLH1, MSH2, MSH6, MUTYH, NBN, NF1, NF2, NSD1, PALB2, PHOX2B, PMS1,
        PMS2, PPM1D, PRF1, PRKAR1A, PTCH1, PTEN, RAD51C, RAD51D, RB1, RECQL4, RET, RHBDF2, RUNX1, SBDS, SDHAF2, SDHB, SDHC, SDHD, SLX4, SMAD4, SMARCA4, SMARCB1, STK11, SUFU,
        TMEM127, TP53, TSC1, TSC2, VHL, WRN, WT1, XPA, XPC;
        public String symbol() { return name() ;}
    }

    private ReportDataSet mrdToMap(Object oTestInfo, Object oDto) {
        final float HEIGHT_ROW = 15;
        final float HEIGHT_GRAPH = 7*HEIGHT_ROW;

        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.mrd.TestInfo testInfo = (com.gcgenome.lims.test.mrd.TestInfo) oTestInfo;
        com.greencross.lims.report.mrd.MrdDto dto = (com.greencross.lims.report.mrd.MrdDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            com.greencross.lims.report.mrd.MrdTemplate template = new MrdTemplateKoKr(new MrdResourceKoKr(doc), testInfo, logoType);

            NumberFormat fmtPct = NumberFormat.getInstance();
            fmtPct.setMaximumFractionDigits(3);

            NumberFormat decimals = NumberFormat.getInstance();
            NumberFormat percentage = new DecimalFormat("0.000");
            percentage.setMaximumFractionDigits(3);

            //상세결과 List 필드명1
            String interpretation1 ="";
            String tmplMrdHistoryByGene1 = "";
            String lblHistoryTableNo1 = "";
            String lblHistoryTableDate1 ="";
            String tmplHistoryTableTotalReadDepth1 ="";
            String tmplHistoryTableClonalReadDepth1 ="";
            String lblCloneTableEquivalent1 ="";
            String lblHistoryTableDepthGenePct1 ="";
            String lblHistoryTableDepthNucelatedPct1 ="";
            String no1 = "";
            String cell1 = "";
            String bCellsValue1 = "";
            String nucleatedCellsValue1 = "";
            String tmplTotalDepth1 = "";
            String tmplTotalDepthVaule1 = "";
            String tmplTotalBCell1 = "";
            String tmplTotalCellValue1 = "";

            //상세결과 List 필드명2
            String interpretation2 ="";
            String tmplMrdHistoryByGene2 = "";
            String lblHistoryTableNo2 = "";
            String lblHistoryTableDate2 ="";
            String tmplHistoryTableTotalReadDepth2 ="";
            String tmplHistoryTableClonalReadDepth2 ="";
            String lblCloneTableEquivalent2 ="";
            String lblHistoryTableDepthGenePct2 ="";
            String lblHistoryTableDepthNucelatedPct2 ="";
            String no2 = "";
            String cell2 = "";
            String bCellsValue2 = "";
            String nucleatedCellsValue2 = "";
            String tmplTotalDepth2 = "";
            String tmplTotalDepthVaule2 = "";
            String tmplTotalBCell2 = "";
            String tmplTotalCellValue2 = "";

            //결과요약 List
            List<String> resultList = new ArrayList<>();

            //상세결과 List
            List<String> geneList = new ArrayList<>();
            List<String> geneList2 = new ArrayList<>();
            List<String> chartList = new ArrayList<>();
            List<String> chartList2 = new ArrayList<>();
            String gene ="";

            //결과요약 List
            if(template.testInfo().genes()!=null && template.testInfo().genes().length > 0) {

                for (int i = 0; i < template.testInfo().genes().length; ++i) {
                    gene = template.testInfo().genes()[i];
                    MrdDto.MrdDtoGeneResult result = dto.last().results().get(gene);

                    //System.out.println(i + "번째 mrd gene =================> " + gene);
                    //System.out.println(i + "mrd result =================> " + String.valueOf(result));

                    //첫번째 상세결과 List에 대한 필드명 get
                    if("TRB".equals(gene) || "IGH".equals(gene)) {
                        tmplMrdHistoryByGene1 =  template.tmplMrdHistoryByGene().replace("%g", gene);
                        interpretation1 = template.tmplInterpretation(dto.last().results().get(gene).result()).replace("%g", gene);
                        lblHistoryTableNo1 = template.lblHistoryTableNo();
                        lblHistoryTableDate1 = template.lblHistoryTableDate();
                        tmplHistoryTableTotalReadDepth1 = template.tmplHistoryTableTotalReadDepth().replace("%g", gene);
                        tmplHistoryTableClonalReadDepth1 = template.tmplHistoryTableClonalReadDepth().replace("%g", gene);
                        lblCloneTableEquivalent1 = template.lblCloneTableEquivalent();
                        lblHistoryTableDepthGenePct1= template.lblHistoryTableDepthGenePct();
                        lblHistoryTableDepthNucelatedPct1= template.lblHistoryTableDepthNucelatedPct();
                        no1 = dto.last().no();
                        cell1 = "Total " + template.testInfo().cell() + " Count*";
                        bCellsValue1 = NumberFormat.getInstance().format(dto.last().results().get(gene).bCells());
                        nucleatedCellsValue1 = NumberFormat.getInstance().format(dto.last().nucleatedCells());
                        tmplTotalDepth1 = template.tmplTotalDepth().replace("%g", gene);
                        tmplTotalDepthVaule1 = NumberFormat.getInstance().format(dto.last().results().get(gene).target().readDepth());
                        tmplTotalBCell1 = template.tmplTotalBCell().replace("%g", gene);
                        tmplTotalCellValue1 = NumberFormat.getInstance().format(dto.last().results().get(gene).bCells());
                    }else{
                        tmplMrdHistoryByGene2 =  template.tmplMrdHistoryByGene().replace("%g", gene);
                        interpretation2 = template.tmplInterpretation(dto.last().results().get(gene).result()).replace("%g", gene);
                        lblHistoryTableNo2 = template.lblHistoryTableNo();
                        lblHistoryTableDate2 = template.lblHistoryTableDate();
                        tmplHistoryTableTotalReadDepth2 = template.tmplHistoryTableTotalReadDepth().replace("%g", gene);
                        tmplHistoryTableClonalReadDepth2 = template.tmplHistoryTableClonalReadDepth().replace("%g", gene);
                        lblCloneTableEquivalent2 = template.lblCloneTableEquivalent();
                        lblHistoryTableDepthGenePct2= template.lblHistoryTableDepthGenePct();
                        lblHistoryTableDepthNucelatedPct2= template.lblHistoryTableDepthNucelatedPct();
                        no2 = dto.last().no();
                        cell2 = "Total " + template.testInfo().cell() + " Count*";
                        bCellsValue2 = NumberFormat.getInstance().format(dto.last().results().get(gene).bCells());
                        nucleatedCellsValue2 = NumberFormat.getInstance().format(dto.last().nucleatedCells());
                        tmplTotalDepth2= template.tmplTotalDepth().replace("%g", gene);
                        tmplTotalDepthVaule2 = NumberFormat.getInstance().format(dto.last().results().get(gene).target().readDepth());
                        tmplTotalBCell2 = template.tmplTotalBCell().replace("%g", gene);
                        tmplTotalCellValue2 = NumberFormat.getInstance().format(dto.last().results().get(gene).bCells());
                    }
//                    System.out.println("mrd gene ==========================> " + gene);
//                    System.out.println("mrd result ==========================> " + template.toString(result.result()));
//                    System.out.println("mrd pctClonalBCells ==========================> " + fmtPct.format(dto.last().results().get(gene).pctClonalBCells()*100));
//                    System.out.println("mrd pctClonalNucelatedCells ==========================> " + fmtPct.format(dto.last().pctClonalNucelatedCells(gene)*100));

                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("gene", gene);
                    rowMap.put("result", template.toString(result.result()));
                    rowMap.put("pctClonalBCells", fmtPct.format(dto.last().results().get(gene).pctClonalBCells()*100));
                    rowMap.put("pctClonalNucelatedCells", fmtPct.format(dto.last().pctClonalNucelatedCells(gene)*100));
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    resultList.add(jo.get("rowMap").toString());

                    //System.out.println("dto.histories() =================================> " + dto.histories());
                    //System.out.println("dto.histories() length ==========================> " + dto.histories().length);

                    //상세결과 History List
                    Map<String, Object> hrowMap = new HashMap<>();
                    Map<String, Object> hrowMap2 = new HashMap<>();
                    Map<String, Object> chartMap = new HashMap<>();
                    Map<String, Object> chartMap2 = new HashMap<>();

                    //System.out.println("i번째 =================================> " + i);
                    if(dto.histories()!=null) {
                        for(int y = dto.histories().length-1; y >= 0; --y) {
                            MrdDto.MrdDtoGeneResult hisResult = dto.histories()[y].results().get(gene);

                            if (i == 0) {
                                hrowMap.put("hisNo", dto.histories()[y].no());
                                hrowMap.put("hisDtf", dto.histories()[y].date().format(dtf));
                                hrowMap.put("readDepth", decimals.format(hisResult.target().readDepth()));
                                hrowMap.put("clonalDepth", decimals.format(hisResult.target().clonalDepth()));
                                hrowMap.put("equivalent", decimals.format(hisResult.equivalent()));
                                hrowMap.put("pctClonalBCells", percentage.format(hisResult.pctClonalBCells()*100));
                                hrowMap.put("pctClonalNucelatedCells", percentage.format(dto.histories()[y].pctClonalNucelatedCells(gene)*100));
                                JSONObject jo1 = new JSONObject();
                                jo1.put("hrowMap", hrowMap);
                                geneList.add(jo1.get("hrowMap").toString());

                            } else if (i == 1) {
                                hrowMap2.put("hisNo", dto.histories()[y].no());
                                hrowMap2.put("hisDtf", dto.histories()[y].date().format(dtf));
                                hrowMap2.put("readDepth", decimals.format(hisResult.target().readDepth()));
                                hrowMap2.put("clonalDepth", decimals.format(hisResult.target().clonalDepth()));
                                hrowMap2.put("equivalent", decimals.format(hisResult.equivalent()));
                                hrowMap2.put("pctClonalBCells", percentage.format(hisResult.pctClonalBCells()*100));
                                hrowMap2.put("pctClonalNucelatedCells", percentage.format(dto.histories()[y].pctClonalNucelatedCells(gene)*100));
                                JSONObject jo2 = new JSONObject();
                                jo2.put("hrowMap2", hrowMap2);
                                geneList2.add(jo2.get("hrowMap2").toString());
                            }

                        }   //history for문

                        float w = (533-90) / dto.histories().length;
                        float x = 90 - w/2;

                        //Chart
                        for(int z = 0; z < dto.histories().length; ++z) {
                            //System.out.println("z번째 =================================> " + z);

                            x += w;
                            MrdDto.MrdHistory h = dto.histories()[z];

                            double v1 = h.results().get(gene).pctClonalBCells();
                            double v2 = h.pctClonalNucelatedCells(gene);
                            float p1 = (float)(v1>0?Math.max((Math.log10(v1) - 1) * HEIGHT_ROW, -HEIGHT_GRAPH):-HEIGHT_GRAPH);
                            float p2 = (float)(v2>0?Math.max((Math.log10(v2) - 1) * HEIGHT_ROW, -HEIGHT_GRAPH):-HEIGHT_GRAPH);

                            if (i == 0) {
                                chartMap.put("name", h.no() + "\n" + h.date());
                                chartMap.put("x", x);
                                chartMap.put("y1", p1);
                                chartMap.put("y2", p2);
                                JSONObject joChart = new JSONObject();
                                joChart.put("chartMap", chartMap);
                                chartList.add(joChart.get("chartMap").toString());
                            }else if (i == 1) {
                                chartMap2.put("name", h.no() + "\n" + h.date());
                                chartMap2.put("x", x);
                                chartMap2.put("y1", p1);
                                chartMap2.put("y2", p2);
                                JSONObject joChart2 = new JSONObject();
                                joChart2.put("chartMap2", chartMap2);
                                chartList2.add(joChart2.get("chartMap2").toString());
                            }

                        }

                    } else {  //history if문

                        if(i==0){
                            hrowMap.put("no", "No clone detected");
                            JSONObject jo1 = new JSONObject();
                            jo1.put("hrowMap", hrowMap);
                            geneList.add(jo1.get("hrowMap").toString());

                        }else if(i==1){
                            hrowMap2.put("no", "No clone detected");
                            JSONObject jo2 = new JSONObject();
                            jo2.put("hrowMap2", hrowMap2);
                            geneList2.add(jo2.get("hrowMap2").toString());
                        }

                    }

                }   //큰 for문

            }else{
                Map<String, Object> norowMap = new HashMap<>();
                norowMap.put("no", "No variant");
                JSONObject jo = new JSONObject();
                jo.put("norowMap", norowMap);
                resultList.add(jo.get("norowMap").toString());
            }
            //System.out.println("resultList ====================== : " + resultList);
            //System.out.println("geneList ======================== : " + geneList);
            //System.out.println("geneList2 ======================== : " + geneList2);
            //System.out.println("chartList ======================== : " + chartList);
            //System.out.println("chartList2 ======================== : " + chartList2);

            reportDataSet.resultList = new JSONArray(resultList);
            reportDataSet.geneList = new JSONArray(geneList);
            reportDataSet.geneList2 = new JSONArray(geneList2);
            reportDataSet.chartList = new JSONArray(chartList);
            reportDataSet.chartList2 = new JSONArray(chartList2);


            Map<String, Object> reportMap  = new HashMap<>();   //필드명
            Map<String, Object> qcMap  = new HashMap<>();   //qc 및 검사정보
            if(template != null) {
                //결과요약 필드명
                reportMap.put("lblGene", template.lblGene());
                reportMap.put("lblResultDetected", template.lblResultDetected());
                reportMap.put("lblClonalCellNumberTotalBCells", template.lblClonalCellNumberTotalBCells());
                reportMap.put("lblClonalCellNumberTotalNucleatedCells", template.lblClonalCellNumberTotalNucleatedCells());
                reportMap.put("interpretation1", interpretation1);
                reportMap.put("tmplMrdHistoryByGene1",tmplMrdHistoryByGene1);
                reportMap.put("lblHistoryTableNo1", lblHistoryTableNo1);
                reportMap.put("lblHistoryTableDate1", lblHistoryTableDate1);
                reportMap.put("tmplHistoryTableTotalReadDepth1", tmplHistoryTableTotalReadDepth1);
                reportMap.put("tmplHistoryTableClonalReadDepth1", tmplHistoryTableClonalReadDepth1);
                reportMap.put("lblCloneTableEquivalent1", lblCloneTableEquivalent1);
                reportMap.put("lblHistoryTableDepthGenePct1", lblHistoryTableDepthGenePct1);
                reportMap.put("lblHistoryTableDepthNucelatedPct1", lblHistoryTableDepthNucelatedPct1);
                reportMap.put("no1", no1);
                reportMap.put("cell1", cell1);
                reportMap.put("bCellsValue1", bCellsValue1);
                reportMap.put("nucleatedCellsValue1", nucleatedCellsValue1);

                reportMap.put("interpretation2", interpretation2);
                reportMap.put("tmplMrdHistoryByGene2",tmplMrdHistoryByGene2);
                reportMap.put("lblHistoryTableNo2", lblHistoryTableNo2);
                reportMap.put("lblHistoryTableDate2", lblHistoryTableDate2);
                reportMap.put("tmplHistoryTableTotalReadDepth2", tmplHistoryTableTotalReadDepth2);
                reportMap.put("tmplHistoryTableClonalReadDepth2", tmplHistoryTableClonalReadDepth2);
                reportMap.put("lblCloneTableEquivalent2", lblCloneTableEquivalent2);
                reportMap.put("lblHistoryTableDepthGenePct2", lblHistoryTableDepthGenePct2);
                reportMap.put("lblHistoryTableDepthNucelatedPct2", lblHistoryTableDepthNucelatedPct2);
                reportMap.put("no2", no2);
                reportMap.put("cell2", cell2);
                reportMap.put("bCellsValue2", bCellsValue2);
                reportMap.put("nucleatedCellsValue2", nucleatedCellsValue2);

                reportMap.put("totalClonalCellCount", "Total Nucleated Cell Count***");
                reportMap.put("lblComments", template.lblComments()[0] +"\n"+ template.lblComments()[1]+"\n"+ template.lblComments()[2]);

                qcMap.put("lblTestMethodEnrichment", template.lblTestMethodEnrichment());
                qcMap.put("method", template.testInfo().method());
                qcMap.put("lblTestPipeline", template.lblTestPipeline());
                qcMap.put("pipeline", template.testInfo().pipeline());
                qcMap.put("lblTestPanel", template.lblTestPanel());
                qcMap.put("panel", template.testInfo().panel());
                qcMap.put("lblTestSequencing", template.lblTestSequencing());
                qcMap.put("sequencing", template.testInfo().sequencing());
                qcMap.put("lblTestReference", template.lblTestReference());
                qcMap.put("reference", template.testInfo().reference());
                qcMap.put("lblQcComments", template.lblQcComments()[0] +"\n"+ template.lblQcComments()[1]);

                qcMap.put("lblInputDna", template.lblInputDna());
                qcMap.put("inputDna", NumberFormat.getInstance().format(dto.last().inputDna()));
                qcMap.put("lblTotalNucleatedCells", template.lblTotalNucleatedCells());
                qcMap.put("nucleatedCells", NumberFormat.getInstance().format(dto.last().nucleatedCells()));

                qcMap.put("tmplTotalDepth1", tmplTotalDepth1);
                qcMap.put("tmplTotalDepthVaule1", tmplTotalDepthVaule1);
                qcMap.put("tmplTotalBCell1", tmplTotalBCell1);
                qcMap.put("tmplTotalCellValue1", tmplTotalCellValue1);

                qcMap.put("tmplTotalDepth2", tmplTotalDepth2);
                qcMap.put("tmplTotalDepthVaule2", tmplTotalDepthVaule2);
                qcMap.put("tmplTotalBCell2", tmplTotalBCell2);
                qcMap.put("tmplTotalCellValue2", tmplTotalCellValue2);

            }
            reportDataSet.reportMap = reportMap;
            reportDataSet.qcMap = qcMap;

            //+++++++++++++++++limitations++++++++++++++++++
            if(template.lblLimitations() != null){
                List<String> indentList =new ArrayList<>();

                for(String limitation: template.lblLimitations()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("indent", limitation);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            //초기화
            template = null;
            gene="";

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","문예솔");
            mapParams.get("testDto").put("reporter","이청화");
            mapParams.get("testDto").put("reviewer","이새미");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet mrdScreenToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.mrd.TestInfo testInfo = (com.gcgenome.lims.test.mrd.TestInfo) oTestInfo;
        com.greencross.lims.report.mrd.MrdScreenDto dto = (com.greencross.lims.report.mrd.MrdScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            com.greencross.lims.report.mrd.MrdScreenTemplate template = new MrdScreenTemplateKoKr(new MrdScreenResourceKoKr(doc), testInfo, logoType);

            NumberFormat fmtPct = NumberFormat.getInstance();
            fmtPct.setMaximumFractionDigits(2);
            fmtPct.setMinimumFractionDigits(2);

            NumberFormat decimals = NumberFormat.getInstance();
            NumberFormat percentage = new DecimalFormat("0.00");
            percentage.setMaximumFractionDigits(2);

            String interpretation = "";
            String tmplCountClonesByGene1 = "";
            String tmplCountClonesByGene2 = "";
            String tmplCloneTableDepth1 = "";
            String tmplCloneTableDepth2 = "";
            String tmplCloneTableDepthPct1 ="";
            String tmplCloneTableDepthPct2 ="";
            String tmplClonalSequence1 = "";
            String tmplClonalSequence2 = "";
            String tmplTotalDepth1 = "";
            String tmplTotalDepth2 = "";
            String tmplTotalDepthVaule1 = "";
            String tmplTotalDepthVaule2 = "";
            String  tmplTotalBCell1 = "";
            String  tmplTotalBCell2= "";
            String tmplTotalCellValue1 = "";
            String tmplTotalCellValue2 = "";

            //결과요약 List
            List<String> resultList = new ArrayList<>();
            List<String> geneList = new ArrayList<>();
            List<String> geneList2 = new ArrayList<>();
            String gene ="";

            if(template.testInfo().genes()!=null && template.testInfo().genes().length > 0) {

                //System.out.println("gene length : " + template.testInfo().genes().length);
                for(int i = 0; i < template.testInfo().genes().length; ++i) {
                    gene = template.testInfo().genes()[i];
                    MrdScreenDto.MrdScreenDtoGeneResult result = dto.results().get(gene);

                    //System.out.println("mrdScreen gene =================> " + gene);
                    //System.out.println("mrdScreen result length =================> " + String.valueOf(result.clones().length));

                    interpretation = result.clones()!=null&&result.clones().length>0?template.tmplInterpretationPositive():template.tmplInterpretationNegative();
                    interpretation = interpretation.replace("%g", gene).replace("%d", String.valueOf(result.clones()!=null?result.clones().length:0));

                    //System.out.println("mrdScreen interpretation =================> " + interpretation);

                    if("TRB".equals(gene) || "IGH".equals(gene)) {
                        tmplCountClonesByGene1 = template.tmplCountClonesByGene().replace("%g", gene);
                        tmplCloneTableDepth1 = template.tmplCloneTableDepth().replace("%g", gene);
                        tmplCloneTableDepthPct1 = template.tmplCloneTableDepthPct().replace("%g", gene);
                        tmplTotalDepth1 = template.tmplTotalDepth().replace("%g", gene);
                        tmplClonalSequence1 = template.tmplClonalSequence().replace("%g", gene);
                        tmplTotalBCell1 = template.tmplTotalBCell().replace("%g", gene);
                        tmplTotalDepthVaule1 = NumberFormat.getInstance().format(dto.results().get(gene).depth());
                        tmplTotalCellValue1 = NumberFormat.getInstance().format(dto.results().get(gene).bCells());
                    }else{
                        tmplCountClonesByGene2 = template.tmplCountClonesByGene().replace("%g", gene);
                        tmplCloneTableDepth2 = template.tmplCloneTableDepth().replace("%g", gene);
                        tmplCloneTableDepthPct2 = template.tmplCloneTableDepthPct().replace("%g", gene);
                        tmplTotalDepth2 = template.tmplTotalDepth().replace("%g", gene);
                        tmplClonalSequence2 = template.tmplClonalSequence().replace("%g", gene);
                        tmplTotalBCell2 = template.tmplTotalBCell().replace("%g", gene);
                        tmplTotalDepthVaule2 = NumberFormat.getInstance().format(dto.results().get(gene).depth());
                        tmplTotalCellValue2 = NumberFormat.getInstance().format(dto.results().get(gene).bCells());
                    }

                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("gene", gene);
                    rowMap.put("clones", String.valueOf(result.clones().length));
                    rowMap.put("clonalCells", fmtPct.format(result.totalClonalCells()));
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    resultList.add(jo.get("rowMap").toString());

                    //상세결과 List
                    Map<String, Object> rrowMap = new HashMap<>();
                    Map<String, Object> rrowMap2 = new HashMap<>();

                    if(result.clones()!=null && result.clones().length > 0) {
                        for(int y = 0; y < result.clones().length; ++y) {

                            if (i == 0) {
                                rrowMap.put("no", result.clones()[y].no());
                                rrowMap.put("regionV", result.clones()[y].regionV());
                                rrowMap.put("regionJ", result.clones()[y].regionJ());
                                rrowMap.put("length", decimals.format(result.clones()[y].length()));
                                rrowMap.put("depth", decimals.format(result.clones()[y].depth()));
                                rrowMap.put("equivalent", decimals.format(result.clones()[y].equivalent(result.lqic().depth())));
                                rrowMap.put("coverage", percentage.format(result.clones()[y].coverage(result.lqic().depth(), result.bCells())));
                                rrowMap.put("sequence", result.clones()[y].sequence());
                                rrowMap.put("interpretation1", interpretation);
                                JSONObject jo1 = new JSONObject();
                                jo1.put("rrowMap", rrowMap);
                                geneList.add(jo1.get("rrowMap").toString());

                            } else if (i == 1) {
                                rrowMap2.put("no", result.clones()[y].no());
                                rrowMap2.put("regionV", result.clones()[y].regionV());
                                rrowMap2.put("regionJ", result.clones()[y].regionJ());
                                rrowMap2.put("length", decimals.format(result.clones()[y].length()));
                                rrowMap2.put("depth", decimals.format(result.clones()[y].depth()));
                                rrowMap2.put("equivalent", decimals.format(result.clones()[y].equivalent(result.lqic().depth())));
                                rrowMap2.put("coverage", percentage.format(result.clones()[y].coverage(result.lqic().depth(), result.bCells())));
                                rrowMap2.put("sequence", result.clones()[y].sequence());
                                rrowMap2.put("interpretation2", interpretation);
                                JSONObject jo2 = new JSONObject();
                                jo2.put("rrowMap2", rrowMap2);
                                geneList2.add(jo2.get("rrowMap2").toString());
                            }

                        }   //for문

                    } else {    //if문 result.clones()!=null && result.clones().length > 0

                        if(i==0){
                            rrowMap.put("no", "No clone detected");
                            JSONObject jo1 = new JSONObject();
                            jo1.put("rrowMap", rrowMap);
                            geneList.add(jo1.get("rrowMap").toString());

                        }else if(i==1){
                            rrowMap2.put("no", "No clone detected");
                            JSONObject jo2 = new JSONObject();
                            jo2.put("rrowMap2", rrowMap2);
                            geneList2.add(jo2.get("rrowMap2").toString());
                        }

                    }

                }   //for문

            }else{
                Map<String, Object> norowMap = new HashMap<>();
                norowMap.put("no", "No variant");
                JSONObject jo = new JSONObject();
                jo.put("norowMap", norowMap);
                resultList.add(jo.get("norowMap").toString());

            }
//            System.out.println("resultList ====================== : " + resultList);
//            System.out.println("geneList ======================== : " + geneList);
//            System.out.println("geneList2 ======================== : " + geneList2);
            reportDataSet.resultList = new JSONArray(resultList);
            reportDataSet.geneList = new JSONArray(geneList);
            reportDataSet.geneList2 = new JSONArray(geneList2);


            //결과요약 써머리
            String shs = "";
            String shsText ="";

            if(dto.somaticMutations()!=null && !dto.somaticMutations().isEmpty()) {
                shs = template.lblSomaticHypermutationStatus() + "\n";
                for(var mutation: dto.somaticMutations()) {
                    String clone = mutation.clone();
                    String status = mutation.hyperMutation();
                    String rate = mutation.mutationRate();
                    if(rate!=null && status.contains("TEXT")) status = status.replace("TEXT", rate);
                    shsText += clone + ": " + status + "\n";
                }
                shs += shsText;
            }

            Map<String, Object> reportMap  = new HashMap<>();
            Map<String, Object> qcMap  = new HashMap<>();   //qc 및 검사정보

            if(template != null) {
                reportMap.put("lblGene", template.lblGene());
                reportMap.put("lblTotalClone", template.lblTotalClone());
                reportMap.put("lblClonalCellNumber", template.lblClonalCellNumber());
                reportMap.put("shs", shs);

                reportMap.put("lblCloneTableNo", template.lblCloneTableNo());
                reportMap.put("lblCloneTableRegionV", template.lblCloneTableRegionV());
                reportMap.put("lblCloneTableRegionJ", template.lblCloneTableRegionJ());
                reportMap.put("lblCloneTableLength", template.lblCloneTableLength());
                reportMap.put("lblCloneTableEquivalent", template.lblCloneTableEquivalent());

                reportMap.put("tmplTotalDepthVaule", NumberFormat.getInstance().format(dto.results().get(gene).depth()));
                reportMap.put("tmplTotalCell", "Total " + template.testInfo().cell() + " Count*");
                reportMap.put("tmplTotalCellValue", NumberFormat.getInstance().format(dto.results().get(gene).bCells()));
                reportMap.put("lblComments", template.lblComments()[0] +"\n"+ template.lblComments()[1]);
                reportMap.put("lblQcComments", template.lblQcComments()[0] +"\n"+ template.lblQcComments()[1]);

                reportMap.put("tmplCountClonesByGene1", tmplCountClonesByGene1);
                reportMap.put("tmplCountClonesByGene2", tmplCountClonesByGene2);
                reportMap.put("tmplCloneTableDepth1", tmplCloneTableDepth1);
                reportMap.put("tmplCloneTableDepth2", tmplCloneTableDepth2);
                reportMap.put("tmplCloneTableDepthPct1", tmplCloneTableDepthPct1);
                reportMap.put("tmplCloneTableDepthPct2", tmplCloneTableDepthPct2);
                reportMap.put("tmplClonalSequence1", tmplClonalSequence1);
                reportMap.put("tmplClonalSequence2", tmplClonalSequence2);
                reportMap.put("tmplTotalDepth1", tmplTotalDepth1);
                reportMap.put("tmplTotalDepth2", tmplTotalDepth2);

                qcMap.put("lblTestMethodEnrichment", template.lblTestMethodEnrichment());
                qcMap.put("method", template.testInfo().method());
                qcMap.put("lblTestPipeline", template.lblTestPipeline());
                qcMap.put("pipeline", template.testInfo().pipeline());
                qcMap.put("lblTestPanel", template.lblTestPanel());
                qcMap.put("panel", template.testInfo().panel());
                qcMap.put("lblTestSequencing", template.lblTestSequencing());
                qcMap.put("sequencing", template.testInfo().sequencing());
                qcMap.put("lblTestReference", template.lblTestReference());
                qcMap.put("reference", template.testInfo().reference());

                qcMap.put("lblInputDna", template.lblInputDna());
                qcMap.put("inputDna", NumberFormat.getInstance().format(dto.inputDna()));
                qcMap.put("lblTotalNucleatedCells", template.lblTotalNucleatedCells());
                qcMap.put("nucleatedCells", NumberFormat.getInstance().format(dto.nucleatedCells()));

                //total depth
                qcMap.put("tmplTotalDepth1", tmplTotalDepth1);
                qcMap.put("tmplTotalDepth2", tmplTotalDepth2);
                qcMap.put("tmplTotalDepthVaule1", tmplTotalDepthVaule1);
                qcMap.put("tmplTotalDepthVaule2", tmplTotalDepthVaule2);

                //t-cell count
                qcMap.put("tmplTotalBCell1", tmplTotalBCell1);
                qcMap.put("tmplTotalCellValue1", tmplTotalCellValue1);
                qcMap.put("tmplTotalBCell2", tmplTotalBCell2);
                qcMap.put("tmplTotalCellValue2", tmplTotalCellValue2);
            }
            reportDataSet.reportMap = reportMap;
            reportDataSet.qcMap = qcMap;

            //+++++++++++++++++limitations++++++++++++++++++
            if(template.lblLimitations() != null){
                List<String> indentList =new ArrayList<>();

                for(String limitation: template.lblLimitations()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("indent", limitation);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            //초기화
            template = null;
            dto.results(null);
            dto.somaticMutations(null);
            shs="";
            shsText="";
            gene="";

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","문예솔");
            mapParams.get("testDto").put("reporter","이청화");
            mapParams.get("testDto").put("reviewer","이새미");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ReportDataSet N159ToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.tmp.N159 testInfo = (com.gcgenome.lims.test.tmp.N159) oTestInfo;
        com.greencross.lims.report.tmp.N159Dto dto = (com.greencross.lims.report.tmp.N159Dto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            N159Template template = new N159TemplateKoKr(new N159ResourceKoKr(doc), testInfo);

            com.greencross.lims.report.tmp.N159Dto.Report report = dto.report();
            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                //System.out.println("reportMap ==================================" + reportMap);
                reportDataSet.reportMap = reportMap;
            }

            com.greencross.lims.report.tmp.N159Dto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                N159Dto.Variant[] variants2 = new N159Dto.Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet_N159(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].vaf(), variants[i].depth(), variants[i].cosmic(), variants[i].tier());
                }
                variantsList = variantList_N159(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            //+++++++++++++++++limitations++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList =new ArrayList<>();
                for(String limitation: template.limitations()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("indent", limitation);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","문예솔");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이새미");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * base single와 동일
     * @param oTestInfo
     * @param oDto
     * @return
     */
    private ReportDataSet geneplusToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.geneplus.TestInfo testInfo = (com.gcgenome.lims.test.geneplus.TestInfo) oTestInfo;
        com.greencross.lims.report.geneplus.GenePlusDto dto = (com.greencross.lims.report.geneplus.GenePlusDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            com.greencross.lims.report.geneplus.GenePlusDto.Report addendum = dto.addendum();
            com.greencross.lims.report.geneplus.GenePlusDto.Report report = dto.report();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);
            Map<String, Object> addendumMap  = new HashMap<>();

            //System.out.println("addendumMap.isEmpty 분기이전 ==================================" + addendumMap.isEmpty());
            if (addendum != null) {
                addendumMap = reportMapSet(addendum.resultText(), addendum.reference(), addendum.omimDisease(), addendum.abbreviation(), addendum.interpretation());
            }
            addendumMap.put("isAddendum", addendumMap.isEmpty());
            //System.out.println("addendumMap.isEmpty 분기이후 ==================================" + addendumMap.isEmpty());
            //addendumMap.put("geneIncidentalFindingsLength",TestWithSingleInfo.GENE_INCIDENTAL_FINDINGS.length);
            reportDataSet.addendumMap = addendumMap;

            if(report != null) {
                Map<String, Object> reportMap = reportMapSet(report.resultText(), report.reference(), report.omimDisease(), report.abbreviation(), report.interpretation());
                reportDataSet.reportMap = reportMap;
            }

            com.greencross.lims.report.geneplus.GenePlusDto.Variant[] variants = dto.report().variants();
            List<String> variantsList = null;
            if (variants != null) {
                Variant[] variants2 = new Variant[variants.length];
                for(int i = 0; i < variants.length; i++) {
                    variants2[i] = variantSet(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa()
                            ,variants[i].zygosity(), variants[i].omim(), variants[i].inherit(), variants[i].clazz());
                }
                variantsList = variantList(variants2,"");
            } else {variantsList = variantNullList("");}
            reportDataSet.variantArr = new JSONArray(variantsList);

            if (addendum != null) {
                com.greencross.lims.report.geneplus.GenePlusDto.Variant[] aVariants = dto.addendum().variants();
                List<String> variantsList2 = null;
                if (aVariants != null) {
                    Variant[] variants2 = new Variant[aVariants.length];
                    for (int i = 0; i < aVariants.length; i++) {
                        variants2[i] = variantSet(aVariants[i].gene(), aVariants[i].dnaChange(), aVariants[i].predictedAa()
                                , aVariants[i].zygosity(), aVariants[i].omim(), aVariants[i].inherit(), aVariants[i].clazz());
                    }
                    variantsList2 = variantList(variants2,"2");
                } else {
                    variantsList2 = variantNullList("2");
                }
                reportDataSet.variantArr2 = new JSONArray(variantsList2);
            }

            //genePlus limitations (타이틀remark) report 들여쓰기를 위한 처리부분
            var mlimit = ((com.gcgenome.lims.test.geneplus.TestInfo) oTestInfo).limitations();

            if(mlimit.length >0) {
                int z=1;
                List<String> indentList =new ArrayList<>();

                for (String mData : mlimit) {
                    Map<String, Object> mrowMap = new HashMap<>();

                    mrowMap.put("num", String.valueOf(z) + ".");    //NUMBER
                    mrowMap.put("indent", mData);                   //limitations

                    JSONObject jo = new JSONObject();
                    jo.put("mrowMap", mrowMap);
                    indentList.add(jo.get("mrowMap").toString());
                    z++;
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            dto.addendum(null);
            dto.report(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }



    //수정테스트중 solidTumor2ToMap 260202
    private ReportDataSet solidTumor2ToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.solidtumor2.TestInfo testInfo = (com.gcgenome.lims.test.solidtumor2.TestInfo) oTestInfo;
        com.greencross.lims.report.solidtumor2.SolidTumorDto dto = (com.greencross.lims.report.solidtumor2.SolidTumorDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);

            List<String> variantsList =new ArrayList<>();
            List<String> variantsList2 =new ArrayList<>();

            //System.out.println("SOLIDTUMOR2 testInfo  =================> " + testInfo);
            //System.out.println("SOLIDTUMOR2 dto  =================> " + dto);

            //Tier3필터
            var variants = Arrays.stream(dto.variants()).filter(c->c.tier().ordinal() < SolidTumorDto.Tier.Tier3.ordinal()).sorted(Comparator.comparing(SolidTumorDto.Variant::tier)).toArray(SolidTumorDto.Variant[]::new);

            //Tier3필터 버전 -- 양성 1pge표출
            if (variants != null) {
                String variantYn = "N";

                for (int i = 0; i < variants.length; i++) {
                    if (variants[i] == null || variants[i].tier() == null) {
                        break;
                    }

                    Map<String, Object> variantMap = new HashMap<>();
                    variantYn = "Y";
                    variantMap.putAll(objectMapSet(variants[i]));

                    //tier 형식 포맷set
                    if(variants[i].tier() != null) {
                        variantMap.put("tier", fmtNumber.format(variants[i].tier().ordinal() + 1));
                        variantMap.put("name", variants[i].tier().name());
                    }

                    //vaf 형식 포맷set
                    if(variants[i].vaf() != null){
                        variantMap.put("vaf", fmtPrecision.format(variants[i].vaf()));
                    }else{
                        variantMap.put("vaf", "-");
                    }

                    JSONObject jo = new JSONObject();
                    jo.put("variantMap", variantMap);
                    variantsList.add(jo.get("variantMap").toString());
                }

                if(variantYn == "N") {
                    variantsList = variantNullList_solid("");
                }

                //System.out.println("SOLIDTUMOR2 variantsList  =================> " + variantsList);
                reportDataSet.variantArr = new JSONArray(variantsList);
            }

            //Tier3노필터 버전 : 양성2page 표출
            if (dto.variants() != null) {
                String variantYn2 = "N";

                for (int z = 0; z < dto.variants().length; z++) {
                    if (dto.variants()[z] == null || dto.variants()[z].tier() == null) {
                        break;
                    }

                    Map<String, Object> variantMap2 = new HashMap<>();
                    variantYn2 = "Y";
                    variantMap2.putAll(objectMapSet(dto.variants()[z]));

                    //tier 형식 포맷set
                    if(dto.variants()[z].tier() != null) {
                        variantMap2.put("tier", fmtNumber.format(dto.variants()[z].tier().ordinal() + 1));
                    }

                    //vaf 형식 포맷set
                    if(dto.variants()[z].vaf() != null){
                        variantMap2.put("vaf", fmtPrecision.format(dto.variants()[z].vaf()));
                    }else{
                        variantMap2.put("vaf", "-");
                    }

                    //depth 형식 포맷set
                    if(dto.variants()[z].depth() != null){
                        variantMap2.put("depth", fmtPrecision.format(dto.variants()[z].depth()));
                    }else{
                        variantMap2.put("depth", "-");
                    }

                    JSONObject jo = new JSONObject();
                    jo.put("variantMap2", variantMap2);
                    variantsList2.add(jo.get("variantMap2").toString());
                }

                if(variantYn2 == "N") {
                    variantsList2 = variantNullList_solid("");
                }
                //System.out.println("SOLIDTUMOR2 variantsList2  =================> " + variantsList2);
                reportDataSet.variantArr2 = new JSONArray(variantsList2);
            }

            Map<String, Object> qcMap = objectMapSet(dto.qc());
            if(dto.qc().msaf() != null) {
                qcMap.put("msaf", fmtNumber.format(dto.qc().msaf()) + "%");
            }
            if(dto.qc().medianExonCoverage() != null) {
                qcMap.put("medianExonCoverage", fmtNumber.format(dto.qc().medianExonCoverage()));
            }
            if(dto.qc().mad() != null) {
                qcMap.put("mad", fmtPrecision2.format(dto.qc().mad()));
            }
            if(dto.qc().pctExonOver1000X() != null) {
                qcMap.put("pctExonOver1000X", fmtNumber.format(dto.qc().pctExonOver1000X()));
            }
            if(dto.qc().mbc() != null) {
                qcMap.put("mbc", fmtPrecision.format(dto.qc().mbc()));
            }
            if(dto.qc().pctExonOver100X() != null) {
                qcMap.put("pctExonOver100X", fmtNumber.format(dto.qc().pctExonOver100X()));
            }
            if(dto.qc().usableMsi() != null) {
                qcMap.put("usableMsi", fmtNumber.format(dto.qc().usableMsi()));
            }
            if(dto.qc().onTargetReads() != null) {
                qcMap.put("onTargetReads", fmtNumber.format(dto.qc().onTargetReads()));
            }
            if(dto.qc().snvQc() != null) {
                qcMap.put("snvQc", dto.qc().snvQc());
            }
            if(dto.qc().cnvQc() != null) {
                qcMap.put("cnvQc", dto.qc().cnvQc());
            }
            if(dto.qc().msiQc() != null) {
                qcMap.put("msiQc", dto.qc().msiQc());
            }
            if(dto.qc().rnaQc() != null) {
                qcMap.put("rnaQc", dto.qc().rnaQc());
            }
            if(dto.qc().purity() != null) {
                qcMap.put("purity", fmtNumber.format(dto.qc().purity()) + "%");
            }

            reportDataSet.qcMap = qcMap;

            Map<String, Object> hyperMap = objectMapSet(dto.hypermutability());
            reportDataSet.hyperMap = hyperMap;

            List<String> geneList =new ArrayList<>();
            var snvs = dto.method().geneSets().stream().filter(gs -> gs.label().contains("SNV/Indel")).findAny().orElse(null);


            //System.out.println("SOLIDTUMOR2 snvs genes  =================> " + snvs.genes());
            //System.out.println("SOLIDTUMOR2 snvs.genes().size()  =================> " + snvs.genes().size());


            if(snvs.genes().size()>0){
                for (int i = 0; i < snvs.genes().size(); i += 10) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < 10; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < snvs.genes().size()) {
                            rowMap.put("gene" + j, snvs.genes().get(geneIndex));
                        } else {
                            rowMap.put("gene" + j, "");
                        }
                    }

                    rowMap.put("size", snvs.genes().size());    //길이체크필드

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneList.add(jo.get("rowMap").toString());
                }

                //System.out.println("SOLIDTUMOR2 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }
            //System.out.println("SOLIDTUMOR2 smallVariants  =================> " + Arrays.stream(testInfo.smallVariants()).toList());
            //System.out.println("SOLIDTUMOR2 smallVariants.length  =================> " + testInfo.smallVariants().length);

            List<String> geneList2 =new ArrayList<>();
            var cnvs = dto.method().geneSets().stream().filter(gs -> gs.label().contains("Copy Number Variation")).findAny().orElse(null);

            if(cnvs.genes().size()>0){
                for (int i = 0; i < cnvs.genes().size(); i += 10) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < 10; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < cnvs.genes().size()) {
                            rowMap.put("gene" + j, cnvs.genes().get(geneIndex));
                        } else {
                            rowMap.put("gene" + j, "");
                        }
                    }

                    rowMap.put("size", cnvs.genes().size());    //길이체크필드
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneList2.add(jo.get("rowMap").toString());
                }
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }

            List<String> geneList3 =new ArrayList<>();
            var fusions = dto.method().geneSets().stream().filter(gs -> gs.label().contains("Fusion")).findAny().orElse(null);

            if(fusions.genes().size()>0){
                for (int i = 0; i < fusions.genes().size(); i += 10) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < 10; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < fusions.genes().size()) {
                            rowMap.put("gene" + j, fusions.genes().get(geneIndex));
                        } else {
                            rowMap.put("gene" + j, "");
                        }
                    }

                    rowMap.put("size", fusions.genes().size());    //길이체크필드
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneList3.add(jo.get("rowMap").toString());
                }
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //solid limitations 들여쓰기를 위한 처리부분
            var mlimit = ((com.gcgenome.lims.test.solidtumor2.TestInfo) oTestInfo).limitations();
            if(mlimit.length >0) {
                int z=1;
                List<String> indentList =new ArrayList<>();

                for (String mData : mlimit) {
                    Map<String, Object> mrowMap = new HashMap<>();

                    mrowMap.put("num", String.valueOf(z) + ".");    //NUMBER
                    mrowMap.put("indent", mData);                   //limitations

                    JSONObject jo = new JSONObject();
                    jo.put("mrowMap", mrowMap);
                    indentList.add(jo.get("mrowMap").toString());
                    z++;
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }

            dto.variants(null);
            dto.qc(null);
            dto.hypermutability(null);
            dto.method(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","문예솔");
            if("N198".equals(testInfo.code()) || "G0022402".equals(testInfo.code()) || "ON198".equals(testInfo.code())) {
                mapParams.get("testDto").put("reporter","이청화");
                mapParams.get("testDto").put("reviewer","이새미");
            }else{
                mapParams.get("testDto").put("reporter","이청화");
                mapParams.get("testDto").put("reviewer","허주영");
            }
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //260319
    private ReportDataSet bloodCancerToMap(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.bloodcancer.TestInfo testInfo = (com.gcgenome.lims.test.bloodcancer.TestInfo) oTestInfo;
        com.greencross.lims.report.bloodcancer.BloodCancerDto dto = (com.greencross.lims.report.bloodcancer.BloodCancerDto) oDto;
        //dto.interpretation("");


        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSet(oTestInfo);
            BloodCancerTemplate template;
            BloodCancerResource resource = null;
            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서

            if("KOKR".equals(testInfo.i18n())){
                template = new BloodCancerTemplateKoKr(resource, testInfo, logoType);
            }else {
                template = new BloodCancerTemplateEnUs(resource, testInfo, logoType);
            }

            //1page
            //+++++++++++++++++++++++++++++++++++++ 결과요약  +++++++++++++++++++++++++++++++++++++++++++++++++++++++
            BloodCancerDto.Result t1 = Arrays.stream(dto.results()).filter(r->r.tier()==BloodCancerDto.Tier.Tier1).findFirst().orElse(new BloodCancerDto.Result());
            BloodCancerDto.Result t2 = Arrays.stream(dto.results()).filter(r->r.tier()==BloodCancerDto.Tier.Tier2).findFirst().orElse(new BloodCancerDto.Result());
            BloodCancerDto.Result t3 = Arrays.stream(dto.results()).filter(r->r.tier()==BloodCancerDto.Tier.Tier3).findFirst().orElse(new BloodCancerDto.Result());

            String g1 = t1.variants()!=null?Arrays.stream(t1.variants()).map(BloodCancerDto.Variant::gene).distinct().collect(Collectors.joining(", ")):"-";
            String g2 = t2.variants()!=null?Arrays.stream(t2.variants()).map(BloodCancerDto.Variant::gene).distinct().collect(Collectors.joining(", ")):"-";
            String g3 = t3.variants()!=null?Arrays.stream(t3.variants()).map(BloodCancerDto.Variant::gene).distinct().collect(Collectors.joining(", ")):"-";

            BloodCancerDto.DrugPhenotype s1 = new BloodCancerDto.DrugPhenotype();
            BloodCancerDto.DrugPhenotype s2 = new BloodCancerDto.DrugPhenotype();

            if("N082".equals(testInfo.code()) || "N094".equals(testInfo.code()) || "ON082".equals(testInfo.code())){
                s1 = Arrays.stream(dto.drugPhenotypes()).filter(g->"NUDT15".equalsIgnoreCase(g.gene())).findFirst().orElse(new BloodCancerDto.DrugPhenotype());
                s2 = Arrays.stream(dto.drugPhenotypes()).filter(g->"TPMT".equalsIgnoreCase(g.gene())).findFirst().orElse(new BloodCancerDto.DrugPhenotype());

                //NUDT15
                List<String> geneList =new ArrayList<>();
                if(s1 != null){
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("gene", s1.gene());
                    rowMap.put("diplotype", s1.diplotype());
                    rowMap.put("alleleStatus", s1.alleleStatus());
                    rowMap.put("phenotype", s1.phenotype());
                    rowMap.put("result", s1.result());
                    rowMap.put("interpretation", s1.interpretation());
                    rowMap.put("pheno", s1.phenotype().replaceAll(" ", "\n"));
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneList.add(jo.get("rowMap").toString());

                    //System.out.println("bloodCancer geneList  =================> " + geneList);
                    reportDataSet.geneList = new JSONArray(geneList);
                }

                //TPMT
                List<String> geneList2 =new ArrayList<>();
                if(s2 != null){
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("gene", s2.gene());
                    rowMap2.put("diplotype", s2.diplotype());
                    rowMap2.put("alleleStatus", s2.alleleStatus());
                    rowMap2.put("phenotype", s2.phenotype());
                    rowMap2.put("result", s2.result());
                    rowMap2.put("interpretation", s2.interpretation());
                    rowMap2.put("pheno", s2.phenotype().replaceAll(" ", "\n"));
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap2", rowMap2);
                    geneList2.add(jo.get("rowMap2").toString());

                    //System.out.println("bloodCancer geneList2  =================> " + geneList2);
                    reportDataSet.geneList2 = new JSONArray(geneList2);
                }
            }

            Map<String, Object> reportMap  = new HashMap<>();
            if(template != null) {
                reportMap.put("lblVariant", template.lblVariant());
                reportMap.put("t1Length", fmtNumber.format(t1.variants()!=null?t1.variants().length:0));
                reportMap.put("t2Length", fmtNumber.format(t2.variants()!=null?t2.variants().length:0));
                reportMap.put("t3Length", fmtNumber.format(t3.variants()!=null?t3.variants().length:0));
                reportMap.put("lblGene", template.lblGene());
                reportMap.put("g1", g1.trim().isEmpty()?"-":g1);
                reportMap.put("g2", g2.trim().isEmpty()?"-":g2);
                reportMap.put("g3", g3.trim().isEmpty()?"-":g3);
                reportMap.put("t1Header", template.lblTier(t1.tier()) + " : " + template.lblTierSignificance(t1.tier()));
                reportMap.put("t2Header", template.lblTier(t2.tier()) + " : " + template.lblTierSignificance(t2.tier()));
                reportMap.put("t3Header", template.lblTier(t3.tier()) + " : " + template.lblTierSignificance(t3.tier()));
                reportMap.put("interpretation1", t1.interpretation());
                reportMap.put("interpretation2", t2.interpretation());
                reportMap.put("interpretation3", t3.interpretation());
                reportMap.put("region", template.testInfo().region());
                reportMap.put("panel", template.testInfo().panel());
                reportMap.put("method", template.testInfo().method());
                reportMap.put("sequencing", template.testInfo().sequencing());
                reportMap.put("pipeline", template.testInfo().pipeline());
                reportMap.put("reference", template.testInfo().reference());

                String meanDepth = dto.meanDepth();
                if(meanDepth!=null && !meanDepth.toUpperCase().contains("X") && !meanDepth.toUpperCase().contains("×")) meanDepth += "X";
                String coverage = dto.coverage();
                if(coverage!=null && !coverage.contains("%")) coverage += "%";

                reportMap.put("qcDna", dto.qcDna());
                reportMap.put("meanDepth", meanDepth);
                reportMap.put("qcLibrary", dto.qcLibrary());
                reportMap.put("coverage", coverage);
                reportMap.put("qcSequencing", dto.qcSequencing());
            }
            reportDataSet.reportMap = reportMap;

            //+++++++++++++++++++++++++++++++++++++ 상세결과  +++++++++++++++++++++++++++++++++++++++++++++++++++++++
            List<String> variantsList = new ArrayList<>();
            List<String> variantsList2 = new ArrayList<>();
            List<String> variantsList3 = new ArrayList<>();

            //Tier1
            if(t1.variants()!=null && t1.variants()!=null && t1.variants().length > 0) {
                for (int y = 0; y < t1.variants().length; ++y) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("no", fmtNumber.format(y+1));
                    rowMap.put("gene", t1.variants()[y].gene());
                    rowMap.put("hgvsc", t1.variants()[y].hgvsc());
                    rowMap.put("hgvsp", t1.variants()[y].hgvsp());
                    rowMap.put("vaf", fmtNumber.format(t1.variants()[y].vaf()));
                    rowMap.put("depth", fmtNumber.format(t1.variants()[y].depth()));
                    rowMap.put("cosmic", t1.variants()[y].cosmic());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    variantsList.add(jo.get("rowMap").toString());
                }
            }else{
                Map<String, Object> norowMap = new HashMap<>();
                norowMap.put("no", "No variant");
                JSONObject jo = new JSONObject();
                jo.put("norowMap", norowMap);
                variantsList.add(jo.get("norowMap").toString());
            }

            //Tier2
            if(t2.variants()!=null && t2.variants()!=null && t2.variants().length > 0) {
                for (int y = 0; y < t2.variants().length; ++y) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("no", fmtNumber.format(y+1));
                    rowMap2.put("gene", t2.variants()[y].gene());
                    rowMap2.put("hgvsc", t2.variants()[y].hgvsc());
                    rowMap2.put("hgvsp", t2.variants()[y].hgvsp());
                    rowMap2.put("vaf", fmtNumber.format(t2.variants()[y].vaf()));
                    rowMap2.put("depth", fmtNumber.format(t2.variants()[y].depth()));
                    rowMap2.put("cosmic", t2.variants()[y].cosmic());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap2", rowMap2);
                    variantsList2.add(jo.get("rowMap2").toString());
                }
            }else{
                Map<String, Object> norowMap2 = new HashMap<>();
                norowMap2.put("no", "No variant");
                JSONObject jo = new JSONObject();
                jo.put("norowMap2", norowMap2);
                variantsList2.add(jo.get("norowMap2").toString());
            }

            //Tier3
            if(t3.variants()!=null && t3.variants()!=null && t3.variants().length > 0) {
                for (int y = 0; y < t3.variants().length; ++y) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("no", fmtNumber.format(y+1));
                    rowMap3.put("gene", t3.variants()[y].gene());
                    rowMap3.put("hgvsc", t3.variants()[y].hgvsc());
                    rowMap3.put("hgvsp", t3.variants()[y].hgvsp());
                    rowMap3.put("vaf", fmtNumber.format(t3.variants()[y].vaf()));
                    rowMap3.put("depth", fmtNumber.format(t3.variants()[y].depth()));
                    rowMap3.put("cosmic", t3.variants()[y].cosmic());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap3", rowMap3);
                    variantsList3.add(jo.get("rowMap3").toString());
                }
            }else{
                Map<String, Object> norowMap3 = new HashMap<>();
                norowMap3.put("no", "No variant");
                JSONObject jo = new JSONObject();
                jo.put("norowMap3", norowMap3);
                variantsList3.add(jo.get("norowMap3").toString());
            }

            reportDataSet.variantArr = new JSONArray(variantsList);
            reportDataSet.variantArr2 = new JSONArray(variantsList2);
            reportDataSet.variantArr3 = new JSONArray(variantsList3);

            //2page
            //+++++++++++++++++limitations++++++++++++++++++
            if(template.lblTestLimitations() != null){
                List<String> indentList =new ArrayList<>();

                for(String limitation: template.lblTestLimitations()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("indent", limitation);

                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //4page
            //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
            List<String> geneEssentList =new ArrayList<>();
            var genesEssent = testInfo.genesEssential();
            int genesEssentRow = 3; // 한 행에 3개의 유전자 정보

            if(genesEssent.length >0){
                for (int i = 0; i < genesEssent.length; i += genesEssentRow) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < genesEssentRow; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < genesEssent.length) {
                            rowMap.put("name"+j, genesEssent[geneIndex].name());
                            rowMap.put("exon"+j, genesEssent[geneIndex].exon());
                            rowMap.put("reference"+j, genesEssent[geneIndex].reference());
                        }else{
                            // 남는 자리는 빈 값으로 채움
                            rowMap.put("name" + j, "");
                            rowMap.put("exon" + j, "");
                            rowMap.put("reference" + j, "");
                        }
                    }
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneEssentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.geneEssentList = new JSONArray(geneEssentList);
            }

            List<String> geneAddList =new ArrayList<>();
            var genesAdd = testInfo.genesSelective();
            int genesAddRow = 3; // 한 행에 3개의 유전자 정보

            if(genesAdd.length >0){
                for (int i = 0; i < genesAdd.length; i += genesAddRow) {
                    Map<String, Object> rowMap = new HashMap<>();

                    for (int j = 0; j < genesAddRow; j++) {
                        int geneIndex = i + j;

                        if (geneIndex < genesAdd.length) {
                            rowMap.put("name"+j, genesAdd[geneIndex].name());
                            rowMap.put("exon"+j, genesAdd[geneIndex].exon());
                            rowMap.put("reference"+j, genesAdd[geneIndex].reference());
                        }else{
                            // 남는 자리는 빈 값으로 채움
                            rowMap.put("name" + j, "");
                            rowMap.put("exon" + j, "");
                            rowMap.put("reference" + j, "");
                        }
                    }
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    geneAddList.add(jo.get("rowMap").toString());
                }
                reportDataSet.geneAddList = new JSONArray(geneAddList);
            }

            //template = null;
            dto.results(null);

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","이청화");
            mapParams.get("testDto").put("reviewer","이새미");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;
            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴1 (N087 연보라색) start ++++++++++++++++++++++++++++++++++++++
    //기본 BASE N088기준 (genomeScreenToMap2)
    //N087, J020, ON087
    private ReportDataSet genomeScreenToMap1(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN087KoKr template;
            GenomeScreenResourceN087KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN087KoKr(doc);
            template = new GenomeScreenTemplateN087KoKr(resource, testInfo);
            var templateN087 = (GenomeScreenTemplateN087)template;

            RiskScreenTemplate<RiskScreenResource> rtemplate;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {

                            var gene = sub.genes()[i];
                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap2 subName : " + sub);
//                            System.out.println("genomeScreenToMap2 geneName : " + gene);
//                            System.out.println("genomeScreenToMap2 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("베타_지중해혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("고호모시스테인혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A2");
                            }else if("파브리병".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A3");
                            }else if("탄력섬유거짓황색종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A4");
                            }else if("카다실".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("카라실".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B2");
                            }else if("백색질_형성장애_동반_망막_혈관병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B3");
                            }else if("심장_긴간격_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("혈관성_엘러스_단로스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("마르판_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D2");
                            }else if("결절성_다발동맥염".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D3");
                            }else if("동맥_비틀림_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D4");
                            }else if("가족성_편마비_편두통".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }else if("모야모야병".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "F1");
                            }else if("아밀로이드_뇌_혈관병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G1");
                            }else if("뇌_소혈관질환".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G2");
                            }else if("뇌구멍증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G3");
                            }else if("가족성_고콜레스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "H1");
                            }else if("FactorVLeiden혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I1");
                            }else if("프로트롬빈_관련_혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I2");
                            }else if("항트롬빈_결핍_혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I3");
                            }else if("단백질C_결핍_혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I4");
                            }else if("단백질S_결핍_혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I5");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                System.out.println("genomeScreen1 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            //rowMap2.put("diseaseName", disease + "\n" + template.diseaseNameScientific(disease));
                            //rowMap2.put("subName", sub + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);

                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
//                System.out.println("genomeScreen geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

//            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }


            //+++++++++++++++++ interpretation  ++++++++++++++++++
            if(template.riskscreens() != null){
                List<String> indentList4 =new ArrayList<>();

                for(var disease: template.riskscreens()) {
                    Map<String, Object> rowMap4 = new HashMap<>();
                    String interpretation = templateN087.summary(disease, riskDto);
                    if(interpretation != null) {
                        rowMap4.put("num", "▶");
                        rowMap4.put("interpretation", interpretation);
                        JSONObject jo4 = new JSONObject();
                        jo4.put("rowMap4", rowMap4);
                        indentList4.add(jo4.get("rowMap4").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList4  =================> " + indentList4);
                reportDataSet.indentList4 = new JSONArray(indentList4);
            }

            //+++++++++++++++++++ 검사결과요약 차트 개발중 ++++++++++++++++++++++++++++++++
            String riskName1 = "";
            String riskName2 = "";
            String riskName3 = "";


            List<String> riskList = new ArrayList<>();
            List<String> tableList = new ArrayList<>();
            List<String> chartList = new ArrayList<>();
            List<String> chartList1 = new ArrayList<>();
            List<String> chartList2 = new ArrayList<>();
            List<String> chartList3 = new ArrayList<>();
            List<String> chartList4 = new ArrayList<>();

            List<String> temp_interpretation1 = new ArrayList<>();   //검사결과1 결과해석
            List<String> temp_recommendations1 = new ArrayList<>();   //검사결과1 권고사항

            List<String> temp_interpretation2 = new ArrayList<>();   //검사결과2 결과해석
            List<String> temp_recommendations2 = new ArrayList<>();   //검사결과2 권고사항

            List<String> temp_interpretation3 = new ArrayList<>();   //검사결과3 결과해석
            List<String> temp_recommendations3 = new ArrayList<>();   //검사결과3 권고사항

            String diseaseSubRiskScreenName1 ="";
            String diseaseSubRiskScreenName2 ="";
            String diseaseSubRiskScreenName3 ="";

            String totalRisk1 ="";
            String totalRisk2 ="";
            String totalRisk3 ="";

            String diseaseHeader1 ="";
            String diseaseHeader2 ="";
            String diseaseHeader3 ="";

            String diseaseInfo1="";
            String diseaseInfo2="";
            String diseaseInfo3="";

            if(template.riskscreens() != null) {
                int cnt =0;
                int lcnt =0;
                int tCnt = 0;
                int cCnt = 0;
                float maxLength = 232.0f;

                Map<String, Object> rowMap = new HashMap<>();
                Map<String, Object> chartMap = new HashMap<>();
                Map<String, Object> chartMap1 = new HashMap<>();
                Map<String, Object> chartMap2 = new HashMap<>();
                Map<String, Object> chartMap3 = new HashMap<>();
                Map<String, Object> chartMap4 = new HashMap<>();




                for(int i=0; i < template.riskscreens().length; i++ ) {
                    var disease = template.riskscreens()[i];
                    GenomeScreenTemplateN087.DiseaseRiskScreenN087 cast = (GenomeScreenTemplateN087.DiseaseRiskScreenN087)disease;
                    String riskName = template.diseaseSubRiskNegative();
                    if(disease.isPositive(riskDto)) {
                        riskName = template.diseaseSubRiskPositive();
                    }

                    if(i==0){
                        riskName1 = riskName;
                        temp_interpretation1 = template.interpretation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                        temp_recommendations1 = template.recommendation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                    }else if(i==1){
                        riskName2 = riskName;
                        temp_interpretation2 = template.interpretation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                        temp_recommendations2 = template.recommendation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                    }else if(i==2){
                        riskName3 = riskName;
                        temp_interpretation3 = template.interpretation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                        temp_recommendations3 = template.recommendation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                    }
                    Map<String, Object> lrowMap = new HashMap<>();
                    for(var sub: cast.subs()) {
                        RiskScreenTemplate.DiseaseSubRiskScreen subDisease = (RiskScreenTemplate.DiseaseSubRiskScreen) sub;
                        long total = Arrays.stream(sub.genes()).flatMap(s-> Arrays.stream(s.snvs())).count();
                        long lrisk = Arrays.stream(sub.genes()).mapToLong(gene->
                                Arrays.stream(gene.snvs()).filter(s-> {
                                    var genotype = riskDto.variantsRiskScreen().get(s);
                                    return sub.isPositive(s, genotype);
                                }).count()).sum();

                        for(var gene: sub.genes()) {
                            //++++++++++++ chart 및 표정보 ++++++++++++++++++++++
                            RiskScreenTemplate.Snv[] snvs = gene.snvs();
                            for(int j = 0; j < snvs.length; ++j) {
                                Map<String, Object> tMap = new HashMap<>();
                                RiskScreenTemplate.Snv snv = snvs[j];
                                String colorGubun = "P";           //컬러는 구분값에 의한 mysuit에서 정의 #274374 -- 표준형

                                var genotype = riskDto.variantsRiskScreen().get(snv);
                                if(sub.isPositive(snv, genotype)) {
                                    colorGubun = "A";              //컬러는 구분값에 의한 mysuit에서 정의 #AD1742 -- 증가형
                                }
                                //Chart 설명부분
                                String genotypeAll = sub.types(snv).stream().map(RiskScreenTemplate.Type::genotype).collect(Collectors.joining("/"));
                                RiskScreenTemplate.Type myType = sub.types(snv).stream().filter(t->t.genotype().equalsIgnoreCase(genotype)).findAny().get();
                                String label = gene.name() + " " + snv.pos() + " " + genotypeAll + " :";
                                String label2 = "나의 유전형빈도(" + (myType.lessThen()?"<":"") + fmtNumber.format(myType.percentage() *100) + "%)";

                                //System.out.println("label : " + label);
                                //System.out.println("label2 :  " + label2);

                                double max = sub.types(snv).stream().mapToDouble(RiskScreenTemplate.Type::percentage).sum();
                                float xTemp = 0;
                                float xTemp1 = 0;
                                float xTemp2 = 0;
                                float xTemp3 = 0;
                                float xTemp4 = 0;


                                //float x2 = 50;    //기존소스
                                float x2 = 2;
                                Color[] colors = new Color[] {
                                        Color.decode("#00A4C7"),
                                        Color.decode("#6DBB53"),
                                        Color.decode("#A1CC54"),
                                        Color.decode("#E68B1B"),
                                        Color.decode("#019DB1"),
                                        Color.decode("#E73673")
                                };
                                float cursor = 0;
                                boolean hit = false;
                                for(int k = 0; k < sub.types(snv).size(); ++k) {


                                    RiskScreenTemplate.Type type = sub.types(snv).get(k);
                                    double w = Math.max(1, type.percentage()/max*RISK_SUMMARY_WIDTH);
                                    Color c = colors[k];
                                    x2 += w;
                                    if(type == myType) {
                                        hit = true;
                                        cursor += w/2;
                                    } else if(!hit) cursor += w;

                                    //float cx = 50+cursor;       //기존소스
                                    //float cx = 45+cursor;
                                    float cx = cursor;

//                                    System.out.println("====================" + tCnt + "로우=========================");
//                                    System.out.println("지놈스크린1 tobe k번째 : " + k);
//                                    System.out.println("지놈스크린1 tobe tCnt : " + tCnt);
//                                    System.out.println("지놈스크린1 tobe genotype : " + genotype);
//                                    System.out.println("지놈스크린1 tobe 챠트색 : "+ c);
//                                    System.out.println("지놈스크린1 tobe 챠트 x2 : "+ x2);
//                                    System.out.println("지놈스크린1 tobe 챠트 x2 소수점버림 : "+  (int) Math.floor(x2) );
//                                    System.out.println("지놈스크린1 tobe 챠트 x2 % : "+    (int) Math.ceil( maxLength / x2 ) );
//                                    System.out.println("지놈스크린1 tobe 챠트 hit : "+ hit);
//                                    System.out.println("지놈스크린1 tobe 챠트 cursor : "+ cursor);
//                                    System.out.println("지놈스크린1 tobe 챠트 cx : "+ (int) Math.ceil( cx ));        //차트 화살표 위치
//                                    System.out.println("xTemp : " + xTemp);
//                                    System.out.println("");

                                    //차트개발진행중
                                    if(tCnt ==0) {
                                        chartMap.put("tCnt", tCnt);
                                        if (xTemp < x2 && xTemp != 0) {
                                            chartMap.put("x" + k, (int) Math.floor(x2 - xTemp));
                                        } else {
                                            chartMap.put("x" + k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if (hit == true) {
                                            chartMap.put("hit", hit);
                                            chartMap.put("cx", (int) Math.ceil(cx));
                                        }
                                        xTemp = x2;

                                    }else if(tCnt ==1){
                                        chartMap1.put("tCnt", tCnt);
                                        if(xTemp1 < x2 && xTemp1 !=0){
                                            chartMap1.put("x"+k, (int) Math.floor(x2 - xTemp1));
                                        }else{
                                            chartMap1.put("x"+k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if(hit == true){
                                            chartMap1.put("hit", hit);
                                            chartMap1.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp1 = x2;

                                    }else if(tCnt ==2){
                                        chartMap2.put("tCnt", tCnt);
                                        if(xTemp2 < x2 && xTemp2 !=0){
                                            chartMap2.put("x"+k, (int) Math.floor(x2 - xTemp2));
                                        }else{
                                            chartMap2.put("x"+k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if(hit == true){
                                            chartMap2.put("hit", hit);
                                            chartMap2.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp2 = x2;

                                    }else if(tCnt ==3){
                                        chartMap3.put("tCnt", tCnt);
                                        if(xTemp3 < x2 && xTemp3 !=0){
                                            chartMap3.put("x"+k, (int) Math.floor(x2 - xTemp3));
                                        }else{
                                            chartMap3.put("x"+k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if(hit == true){
                                            chartMap3.put("hit", hit);
                                            chartMap3.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp3 = x2;

                                    }else if(tCnt ==4){
                                        chartMap4.put("tCnt", tCnt);
                                        if(xTemp4 < x2 && xTemp4 !=0){
                                            chartMap4.put("x"+k, (int) Math.floor(x2 - xTemp4));
                                        }else{
                                            chartMap4.put("x"+k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if(hit == true){
                                            chartMap4.put("hit", hit);
                                            chartMap4.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp4 = x2;
                                    }

                                }
                                tMap.put("geneName", gene.name());
                                tMap.put("genotype", genotype);
                                tMap.put("colorGubun", colorGubun);
                                tMap.put("label", label);
                                tMap.put("label2", label2);

                                JSONObject to = new JSONObject();
                                to.put("tMap", tMap);
                                tableList.add(to.get("tMap").toString());

                                tCnt++;
                            }

                            //++++++++++++++++++++++++++++++++++++++++++++++++
                            var height = 5f;
                            var risk = subDisease.risk(gene, (GenomeScreenWithRiskScreenDto) riskDto);

                            if(subDisease.isPositive(gene, (GenomeScreenWithRiskScreenDto) riskDto)) {
                                height = Math.min(GRAPH_HEIGHT-20, (float)(5*risk));
                            }

                            //검사결과 요약 및 리스크
                            rowMap.put("risk" +cnt,template.risk(risk));
                            rowMap.put("height" +cnt, height);
                            rowMap.put("summayGeneName" +cnt, gene.name());

                            //+++++++++++++우측++++++++++++++++++++
                            // 검사결과
                            rowMap.put("headerGeneName" +cnt, "검사 유전자 정보 - " + gene.name() + " 유전자");
                            rowMap.put("geneRiskScreenInfo" +cnt, template.geneRiskScreenInfo(gene));
                            cnt++;

                        }   //세번째 for문

                        if(lcnt==0){
                            diseaseSubRiskScreenName1 = templateN087.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk1 = total + " 개중 " + lrisk + "개 위험";
                            diseaseHeader1 = "질환 정보 - " + template.diseaseRiskScreenName(disease) + "이란?";
                            diseaseInfo1 = template.diseaseRiskScreenInfo(disease);
                        }else if(lcnt==1) {
                            diseaseSubRiskScreenName2 = template.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk2 = total + " 개중 " + lrisk + "개 위험";
                            diseaseHeader2 = "질환 정보 - " + template.diseaseRiskScreenName(disease) + "이란?";
                            diseaseInfo2 = template.diseaseRiskScreenInfo(disease);
                        }else if(lcnt==2) {
                            diseaseSubRiskScreenName3 = template.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk3 = total + " 개중 " + lrisk + "개 위험";
                            diseaseHeader3 = "질환 정보 - " + template.diseaseRiskScreenName(disease) + "이란?";
                            diseaseInfo3 = template.diseaseRiskScreenInfo(disease);
                        }
                        lcnt++;
                    }   //두번째 for문

                }   //첫번째 for문
                JSONObject jo = new JSONObject();
                jo.put("rowMap", rowMap);
                riskList.add(jo.get("rowMap").toString());

                //chart
                JSONObject chartJo = new JSONObject();
                chartJo.put("chartMap", chartMap);
                chartList.add(chartJo.get("chartMap").toString());

                JSONObject chartJo1 = new JSONObject();
                chartJo1.put("chartMap1", chartMap1);
                chartList1.add(chartJo1.get("chartMap1").toString());

                JSONObject chartJo2 = new JSONObject();
                chartJo2.put("chartMap2", chartMap2);
                chartList2.add(chartJo2.get("chartMap2").toString());

                JSONObject chartJo3 = new JSONObject();
                chartJo3.put("chartMap3", chartMap3);
                chartList3.add(chartJo3.get("chartMap3").toString());

                JSONObject chartJo4 = new JSONObject();
                chartJo4.put("chartMap4", chartMap4);
                chartList4.add(chartJo4.get("chartMap4").toString());


                reportDataSet.riskList = new JSONArray(riskList);
                reportDataSet.tableList = new JSONArray(tableList);
                reportDataSet.chartList = new JSONArray(chartList);
                reportDataSet.chartList1 = new JSONArray(chartList1);
                reportDataSet.chartList2 = new JSONArray(chartList2);
                reportDataSet.chartList3 = new JSONArray(chartList3);
                reportDataSet.chartList4 = new JSONArray(chartList4);
            }
//            System.out.println("지놈스크린 tableList 좌측  =================> " + tableList);
//            System.out.println("지놈스크린1 chartList 좌측  =================> " + chartList);
//            System.out.println("지놈스크린1 chartList1 좌측  =================> " + chartList1);
//            System.out.println("지놈스크린1 chartList2 좌측  =================> " + chartList2);
//            System.out.println("지놈스크린1 chartList3 좌측  =================> " + chartList3);
//            System.out.println("지놈스크린1 chartList4 좌측  =================> " + chartList4);
//            System.out.println("지놈스크린1 riskList 우측  =================> " + riskList);
//            System.out.println("+++++++++++++++++++++++++++++ end +++++++++++++++++++++++++++++++++++++++++++++++++++++++" );

            //검사결과1 결과해석
            String interpretation1 ="";
            String interpretation2 ="";
            String interpretation3 ="";

            if(temp_interpretation1 != null){
                String temp = "";
                int cnt = 0;
                for(String interpretation: temp_interpretation1) {
                    if(cnt==0){
                        temp = interpretation + "\n";
                        interpretation1 += temp;
                    }else if(cnt==1){
                        temp = interpretation + "\n";
                        interpretation2 += temp;
                    }else if(cnt==2){
                        temp = interpretation + "\n";
                        interpretation3 += temp;
                    }
                    cnt++;
                }
            }

            //검사결과1 권고사항
            String recommendation1 ="";
            if(temp_recommendations1 != null){
                String temp = "";
                for(String recommendation: temp_recommendations1) {
                    temp = recommendation + "\n";
                    recommendation1 += temp;
                }
            }

            //+++++++++++++++++ 검사결과2 결과해석  ++++++++++++++++++
            List<String> indentList5 =new ArrayList<>();
            if(temp_interpretation2!= null){
                for(String interpretation: temp_interpretation2) {
                    Map<String, Object> rowMap5 = new HashMap<>();
                    if(interpretation != null) {
                        rowMap5.put("num", "-");
                        rowMap5.put("interpretation", interpretation);
                        JSONObject jo5 = new JSONObject();
                        jo5.put("rowMap5", rowMap5);
                        indentList5.add(jo5.get("rowMap5").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList5  =================> " + indentList5);
                reportDataSet.indentList5 = new JSONArray(indentList5);
            }

            //+++++++++++++++++ 검사결과2 권고사항  ++++++++++++++++++
            List<String> indentList6 =new ArrayList<>();
            if(temp_recommendations2!= null){
                for(String recommendation: temp_recommendations2) {
                    Map<String, Object> rowMap6 = new HashMap<>();
                    if(recommendation != null) {
                        rowMap6.put("num", "-");
                        rowMap6.put("recommendation", recommendation);
                        JSONObject jo6 = new JSONObject();
                        jo6.put("rowMap6", rowMap6);
                        indentList6.add(jo6.get("rowMap6").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList6  =================> " + indentList6);
                reportDataSet.indentList6 = new JSONArray(indentList6);
            }


            //+++++++++++++++++ 검사결과3 결과해석  ++++++++++++++++++
            List<String> indentList9 =new ArrayList<>();
            if(temp_interpretation3!= null){
                for(String interpretation: temp_interpretation3) {
                    Map<String, Object> rowMap9 = new HashMap<>();
                    if(interpretation != null) {
                        rowMap9.put("num", "-");
                        rowMap9.put("interpretation", interpretation);
                        JSONObject jo9 = new JSONObject();
                        jo9.put("rowMap9", rowMap9);
                        indentList9.add(jo9.get("rowMap9").toString());
                    }
                }
                //System.out.println("지놈스크린1 indentList9  =================> " + indentList9);
                reportDataSet.indentList9 = new JSONArray(indentList9);
            }

            //+++++++++++++++++ 검사결과3 권고사항  ++++++++++++++++++
            List<String> indentList10 =new ArrayList<>();
            if(temp_recommendations3!= null){
                for(String recommendation: temp_recommendations3) {
                    Map<String, Object> rowMap10 = new HashMap<>();
                    if(recommendation != null) {
                        rowMap10.put("num", "-");
                        rowMap10.put("recommendation", recommendation);
                        JSONObject jo10 = new JSONObject();
                        jo10.put("rowMap10", rowMap10);
                        indentList10.add(jo10.get("rowMap10").toString());
                    }
                }
                //System.out.println("지놈스크린1 indentList10  =================> " + indentList10);
                reportDataSet.indentList10 = new JSONArray(indentList10);
            }



            if(template.riskfactors() != null){
                List<String> riskList2 =new ArrayList<>();
                for(int i  = 0; i < template.riskfactors().length; i++) {
                    Map<String, Object> riskMap = new HashMap<>();
                    RiskScreenTemplate.RiskFactor risk = template.riskfactors()[i];

                    riskMap.put("riskName", template.toString(risk));
                    riskMap.put("riskValue", template.risk(risk.risk()));

                    JSONObject ro = new JSONObject();
                    ro.put("riskMap", riskMap);
                    riskList2.add(ro.get("riskMap").toString());
                }
                reportDataSet.riskList2 = new JSONArray(riskList2);
                System.out.println("tobe 지놈스크린1 riskList2 : " + riskList2);
            }

            //+++++++++++++++++ 참고논문  ++++++++++++++++++
            List<String> indentList8 =new ArrayList<>();
            int n = template.referencesRiskScreen().length;

            if(template.referencesRiskScreen()!= null){
                for(int i = 0; i <= template.referencesRiskScreen().length/2; ++i) {
                    Map<String, Object> rowMap8 = new HashMap<>();

                    rowMap8.put("num1", (i+1) + ".");
                    rowMap8.put("indent1", template.referencesRiskScreen()[i].text());
                    if(n/2+i+1 < template.referencesRiskScreen().length) {
                        rowMap8.put("num2", (n/2+i+2) + ".");
                        rowMap8.put("indent2", template.referencesRiskScreen()[n/2+i+1].text());
                    }

                    JSONObject jo8 = new JSONObject();
                    jo8.put("rowMap8", rowMap8);
                    indentList8.add(jo8.get("rowMap8").toString());

                }
                //System.out.println("지놈스크린 indentList8  =================> " + indentList8);
                reportDataSet.indentList8 = new JSONArray(indentList8);
            }

            //+++++++++++ 검사유전자별 임상적 의미 ++++++++++++++++
            List<RiskScreenTemplate.GeneRiskScreen> genes2 = Arrays.stream(template.riskscreens())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream)
                    .filter(g->g.tier() == RiskScreenTemplate.Tier.Tier2)
                    .distinct().sorted()
                    .collect(Collectors.toList());

            List<String> riskTier2 =new ArrayList<>();
            for(int i = 0; i < genes2.size(); ++i) {
                Map<String, Object> riskTierMap2 = new HashMap<>();

                RiskScreenTemplate.GeneRiskScreen gene2 = genes2.get(i);
//                System.out.println("지놈스크린1 gene2  =================> " + gene2);
//                System.out.println("지놈스크린1 gene2.tier()  =================> " + gene2.tier());

                if ( "Tier2".equals(  String.valueOf(gene2.tier())) )  {
                    riskTierMap2.put("geneCode",  gene2.name());
                    riskTierMap2.put("geneNameEng", templateN087.clinicalReference(gene2));
                    riskTierMap2.put("geneNameKor", templateN087.clinicalMeaning(gene2));

//                    System.out.println("지놈스크린1 riskTier2 name  =================> " + gene2.name());
//                    System.out.println("지놈스크린1 riskTier2 clinicalReference =================> " + templateN087.clinicalReference(gene2));
//                    System.out.println("지놈스크린1 riskTier2 clinicalMeaning  =================> " + templateN087.clinicalMeaning(gene2));
                    JSONObject to2 = new JSONObject();
                    to2.put("riskTierMap2", riskTierMap2);
                    riskTier2.add(to2.get("riskTierMap2").toString());
                }
            }
            reportDataSet.riskTier2 = new JSONArray(riskTier2);
            //System.out.println("지놈스크린1 riskTier2  =================> " + riskTier2);

            List<RiskScreenTemplate.GeneRiskScreen> genes3 = Arrays.stream(template.riskscreens())
                    .map(RiskScreenTemplate.DiseaseRiskScreen::subs).flatMap(Arrays::stream)
                    .map(RiskScreenTemplate.DiseaseSubRiskScreen::genes).flatMap(Arrays::stream)
                    .filter(g->g.tier() == RiskScreenTemplate.Tier.Tier3)
                    .distinct().sorted()
                    .collect(Collectors.toList());

            List<String> riskTier3 =new ArrayList<>();
            for(int i = 0; i < genes3.size(); ++i) {
                Map<String, Object> riskTierMap3 = new HashMap<>();
                riskTierMap3.put("geneName", genes3.get(i).name());

                JSONObject jo3 = new JSONObject();
                jo3.put("riskTierMap3", riskTierMap3);
                riskTier3.add(jo3.get("riskTierMap3").toString());
            }
            reportDataSet.riskTier3 = new JSONArray(riskTier3);
            //System.out.println("riskTier3 =======================> " + riskTier3);


            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());

                //System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
                //System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());
                tpMap.put("lblSummaryInfoRiskScreen", template.lblSummaryInfoRiskScreen());

                //+++++++++++검사결과 요약+++++++++++++++++++
                tpMap.put("riskName1", riskName1);
                tpMap.put("riskName2", riskName2);
                tpMap.put("riskName3", riskName3);
                tpMap.put("interpretation1", interpretation1);       //검사결과1  결과해석1(들여쓰기)
                tpMap.put("interpretation2", interpretation2);       //검사결과1  결과해석2(들여쓰기)
                tpMap.put("interpretation3", interpretation3);       //검사결과1  결과해석3(들여쓰기)
                tpMap.put("recommendation1", recommendation1);       //검사결과1  권고사항(들여쓰기)
                tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());

                //검사결과 좌측 표 및 차트
                tpMap.put("diseaseSubRiskScreenName1", diseaseSubRiskScreenName1);
                tpMap.put("diseaseSubRiskScreenName2", diseaseSubRiskScreenName2);
                tpMap.put("diseaseSubRiskScreenName3", diseaseSubRiskScreenName3);
                tpMap.put("totalRisk1", totalRisk1);
                tpMap.put("totalRisk2", totalRisk2);
                tpMap.put("totalRisk3", totalRisk3);

                //검사결과 우측 질환정보
                tpMap.put("diseaseHeader1", diseaseHeader1);
                tpMap.put("diseaseHeader2", diseaseHeader2);
                tpMap.put("diseaseHeader3", diseaseHeader3);
                tpMap.put("diseaseInfo1", diseaseInfo1);
                tpMap.put("diseaseInfo2", diseaseInfo2);
                tpMap.put("diseaseInfo3", diseaseInfo3);

                tpMap.put("lblLifestyleResultHeader", template.lblLifestyleResultHeader(riskDto));

                //riskScreeen 결과 컬러
                String riskColor = "";
                if(template.isLifestyleResultPositive(riskDto)) riskColor = "A";        //컬러는 구분값에 의한 mysuit에서 정의 #AD1742 -- 미표준
                else riskColor = "P";                                                   //컬러는 구분값에 의한 mysuit에서 정의 #274374 -- 표준

                if(riskColor != ""){
                    tpMap.put("riskColor", riskColor);
                }
                //System.out.println("riskColor : " + riskColor);
                tpMap.put("lblLifestyleResultValue", template.lblLifestyleResultValue(riskDto));
                tpMap.put("lblGuideDietInfo", template.lblGuideDietInfo());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","기창석");
            mapParams.get("testDto").put("reviewer","설창안");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴1 end ++++++++++++++++++++++++++++++++++++++


    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴2 N088(주황색) start ++++++++++++++++++++++++++++++++++++++
    //N088, J021, ON088
    private ReportDataSet genomeScreenToMap2(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN088KoKr template;
            GenomeScreenResourceN088KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN088KoKr(doc);
            template = new GenomeScreenTemplateN088KoKr(resource, testInfo);
            var templateN088 = (GenomeScreenTemplateN088)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {
                            var gene = sub.genes()[i];
                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap2 subName : " + sub);
//                            System.out.println("genomeScreenToMap2 geneName : " + gene);
//                            System.out.println("genomeScreenToMap2 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("가족성_고콜레스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("뇌건황색종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A2");
                            }else if("시토스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A3");
                            }else if("고알파지질단백혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A4");
                            }else if("스타틴_부작용".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("저베타지질단백혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("저알파지질단백혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C2");
                            }else if("이상베타지질단백혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("복합_고지질혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D2");
                            }else if("가족성_지질단백_지질분해효소_결핍증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }else if("고중성지방혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E2");
                            }else if("알스트롬_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E3");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");

                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
//                System.out.println("genomeScreen geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

//            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", templateN088.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", templateN088.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", templateN088.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }


            //+++++++++++++++++ interpretation  ++++++++++++++++++
            if(template.riskscreens() != null){
                List<String> indentList4 =new ArrayList<>();

                for(var disease: template.riskscreens()) {
                    Map<String, Object> rowMap4 = new HashMap<>();
                    String interpretation = templateN088.summary(disease, riskDto);
                    if(interpretation != null) {
                        rowMap4.put("num", "▶");
                        rowMap4.put("interpretation", interpretation);
                        JSONObject jo4 = new JSONObject();
                        jo4.put("rowMap4", rowMap4);
                        indentList4.add(jo4.get("rowMap4").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList4  =================> " + indentList4);
                reportDataSet.indentList4 = new JSONArray(indentList4);
            }

            //+++++++++++++++++++ 검사결과요약 차트 개발중 ++++++++++++++++++++++++++++++++
            String riskName1 = "";
            String riskName2 = "";

            List<String> riskList = new ArrayList<>();
            List<String> tableList = new ArrayList<>();
            List<String> chartList = new ArrayList<>();
            List<String> chartList1 = new ArrayList<>();
            List<String> chartList2 = new ArrayList<>();
            List<String> chartList3 = new ArrayList<>();
            List<String> chartList4 = new ArrayList<>();

            List<String> temp_interpretation1 = new ArrayList<>();   //검사결과1 결과해석
            List<String> temp_recommendations1 = new ArrayList<>();   //검사결과1 권고사항

            List<String> temp_interpretation2 = new ArrayList<>();   //검사결과2 결과해석
            List<String> temp_recommendations2 = new ArrayList<>();   //검사결과2 권고사항

            String diseaseSubRiskScreenName1 ="";
            String diseaseSubRiskScreenName2 ="";
            String diseaseSubRiskScreenName3 ="";

            String totalRisk1 ="";
            String totalRisk2 ="";
            String totalRisk3 ="";

            if(template.riskscreens() != null) {
                int cnt =0;
                int lcnt =0;
                int tCnt = 0;
                int cCnt = 0;
                float maxLength = 232.0f;

                Map<String, Object> rowMap = new HashMap<>();
                Map<String, Object> chartMap = new HashMap<>();
                Map<String, Object> chartMap1 = new HashMap<>();
                Map<String, Object> chartMap2 = new HashMap<>();
                Map<String, Object> chartMap3 = new HashMap<>();
                Map<String, Object> chartMap4 = new HashMap<>();

                for(int i=0; i < template.riskscreens().length; i++ ) {
                    var disease = template.riskscreens()[i];
                    GenomeScreenTemplateN088.DiseaseRiskScreenN088 cast = (GenomeScreenTemplateN088.DiseaseRiskScreenN088)disease;
                    String riskName = template.diseaseSubRiskNegative();
                    if(disease.isPositive(riskDto)) {
                        riskName = template.diseaseSubRiskPositive();
                    }

                    if(i==0){
                        riskName1 = riskName;
                        temp_interpretation1 = template.interpretation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                        temp_recommendations1 = template.recommendation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                    }else if(i==1){
                        riskName2 = riskName;
                        temp_interpretation2 = template.interpretation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                        temp_recommendations2 = template.recommendation(disease , (GenomeScreenWithRiskScreenDto) riskDto);
                    }
                    Map<String, Object> lrowMap = new HashMap<>();
                    for(var sub: cast.subs()) {
                        RiskScreenTemplate.DiseaseSubRiskScreen subDisease = (RiskScreenTemplate.DiseaseSubRiskScreen) sub;
                        long total = Arrays.stream(sub.genes()).flatMap(s-> Arrays.stream(s.snvs())).count();
                        long lrisk = Arrays.stream(sub.genes()).mapToLong(gene->
                                Arrays.stream(gene.snvs()).filter(s-> {
                                    var genotype = riskDto.variantsRiskScreen().get(s);
                                    return sub.isPositive(s, genotype);
                                }).count()).sum();

                        for(var gene: sub.genes()) {
                            //++++++++++++ chart 및 표정보 ++++++++++++++++++++++
                            RiskScreenTemplate.Snv[] snvs = gene.snvs();
                            for(int j = 0; j < snvs.length; ++j) {
                                Map<String, Object> tMap = new HashMap<>();
                                RiskScreenTemplate.Snv snv = snvs[j];
                                String colorGubun = "P";           //컬러는 구분값에 의한 mysuit에서 정의 #274374 -- 표준형

                                var genotype = riskDto.variantsRiskScreen().get(snv);
                                if(sub.isPositive(snv, genotype)) {
                                    colorGubun = "A";              //컬러는 구분값에 의한 mysuit에서 정의 #AD1742 -- 증가형
                                }
                                //Chart 설명부분
                                String genotypeAll = sub.types(snv).stream().map(RiskScreenTemplate.Type::genotype).collect(Collectors.joining("/"));
                                RiskScreenTemplate.Type myType = sub.types(snv).stream().filter(t->t.genotype().equalsIgnoreCase(genotype)).findAny().get();
                                String label = gene.name() + " " + snv.pos() + " " + genotypeAll + " :";
                                String label2 = "나의 유전형빈도(" + (myType.lessThen()?"<":"") + fmtNumber.format(myType.percentage() *100) + "%)";

                                //System.out.println("label : " + label);
                                //System.out.println("label2 :  " + label2);

                                double max = sub.types(snv).stream().mapToDouble(RiskScreenTemplate.Type::percentage).sum();
                                float xTemp = 0;
                                float xTemp1 = 0;
                                float xTemp2 = 0;
                                float xTemp3 = 0;
                                float xTemp4 = 0;


                                //float x2 = 50;    //기존소스
                                float x2 = 2;
                                Color[] colors = new Color[] {
                                        Color.decode("#00A4C7"),
                                        Color.decode("#6DBB53"),
                                        Color.decode("#A1CC54"),
                                        Color.decode("#E68B1B"),
                                        Color.decode("#019DB1"),
                                        Color.decode("#E73673")
                                };
                                float cursor = 0;
                                boolean hit = false;
                                for(int k = 0; k < sub.types(snv).size(); ++k) {
                                    RiskScreenTemplate.Type type = sub.types(snv).get(k);
                                    double w = Math.max(1, type.percentage()/max*RISK_SUMMARY_WIDTH);
                                    Color c = colors[k];
                                    x2 += w;
                                    if(type == myType) {
                                        hit = true;
                                        cursor += w/2;
                                    } else if(!hit) cursor += w;

                                    //float cx = 50+cursor;       //기존소스
                                    float cx = 45+cursor;

//                                    System.out.println("");
//                                    System.out.println("tobe k번째 : " + k);
//                                    System.out.println("tobe tCnt : " + tCnt);
//                                    System.out.println("tobe genotype : " + genotype);
//                                    System.out.println("tobe 챠트색 : "+ c);
//                                    System.out.println("tobe 챠트 x2 : "+ x2);
//                                    System.out.println("tobe 챠트 x2 소수점버림 : "+  (int) Math.floor(x2) );
//                                    System.out.println("tobe 챠트 x2 % : "+    (int) Math.ceil( maxLength / x2 ) );
//                                    System.out.println("tobe 챠트 hit : "+ hit);
//                                    System.out.println("tobe 챠트 cursor : "+ cursor);
//                                    System.out.println("tobe 챠트 cx : "+ (int) Math.ceil( cx ));        //차트 화살표 위치
//                                    System.out.println("");
//
//                                    System.out.println("xTemp : " + xTemp);


                                    //차트개발진행중
                                    if(tCnt ==0) {
                                        chartMap.put("tCnt", tCnt);
                                        if (xTemp < x2 && xTemp != 0) {
                                            chartMap.put("x" + k, (int) Math.floor(x2 - xTemp));
                                        } else {
                                            chartMap.put("x" + k, (int) Math.floor(x2));      //xTemp 0일경우
                                        }
                                        if (hit == true) {
                                            chartMap.put("hit", hit);
                                            chartMap.put("cx", (int) Math.ceil(cx));
                                        }
                                        xTemp = x2;

                                    }else if(tCnt ==1){
                                        chartMap1.put("tCnt", tCnt);
                                        if(xTemp1 < x2 && xTemp1 !=0){
                                            chartMap1.put("x"+k, (int) Math.floor(x2 - xTemp1));
                                        }else{
                                            chartMap1.put("x"+k, (int) Math.floor(x2));      //xTemp1 0일경우
                                        }
                                        if(hit == true){
                                            chartMap1.put("hit", hit);
                                            chartMap1.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp1 = x2;

                                    }else if(tCnt ==2){
                                        chartMap2.put("tCnt", tCnt);
                                        if(xTemp2 < x2 && xTemp2 !=0){
                                            chartMap2.put("x"+k, (int) Math.floor(x2 - xTemp2));
                                        }else{
                                            chartMap2.put("x"+k, (int) Math.floor(x2));      //xTemp2 0일경우
                                        }
                                        if(hit == true){
                                            chartMap2.put("hit", hit);
                                            chartMap2.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp2 = x2;

                                    }else if(tCnt ==3){
                                        chartMap3.put("tCnt", tCnt);
                                        if(xTemp3 < x2 && xTemp3 !=0){
                                            chartMap3.put("x"+k, (int) Math.floor(x2 - xTemp3));
                                        }else{
                                            chartMap3.put("x"+k, (int) Math.floor(x2));      //xTemp3 0일경우
                                        }
                                        if(hit == true){
                                            chartMap3.put("hit", hit);
                                            chartMap3.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp3 = x2;

                                    }else if(tCnt ==4){
                                        chartMap4.put("tCnt", tCnt);
                                        if(xTemp4 < x2 && xTemp4 !=0){
                                            chartMap4.put("x"+k, (int) Math.floor(x2 - xTemp4));
                                        }else{
                                            chartMap4.put("x"+k, (int) Math.floor(x2));      //xTemp4 0일경우
                                        }
                                        if(hit == true){
                                            chartMap4.put("hit", hit);
                                            chartMap4.put("cx",  (int) Math.ceil(cx));
                                        }
                                        xTemp4 = x2;
                                    }

                                }
                                tMap.put("geneName", gene.name());
                                tMap.put("genotype", genotype);
                                tMap.put("colorGubun", colorGubun);
                                tMap.put("label", label);
                                tMap.put("label2", label2);

                                JSONObject to = new JSONObject();
                                to.put("tMap", tMap);
                                tableList.add(to.get("tMap").toString());

                                tCnt++;
                            }

                            //++++++++++++++++++++++++++++++++++++++++++++++++
                            var height = 5f;
                            var risk = subDisease.risk(gene, (GenomeScreenWithRiskScreenDto) riskDto);

                            if(subDisease.isPositive(gene, (GenomeScreenWithRiskScreenDto) riskDto)) {
                                height = Math.min(GRAPH_HEIGHT-20, (float)(5*risk));
                            }

                            //검사결과 요약 및 리스크
                            rowMap.put("risk" +cnt,template.risk(risk));
                            rowMap.put("height" +cnt, height);
                            rowMap.put("summayGeneName" +cnt, gene.name());

                            //+++++++++++++우측++++++++++++++++++++
                            // 검사결과
                            rowMap.put("headerGeneName" +cnt, "검사 유전자 정보 - " + gene.name() + " 유전자");
                            rowMap.put("geneRiskScreenInfo" +cnt, template.geneRiskScreenInfo(gene));
                            cnt++;

                        }   //세번째 for문

                        if(lcnt==0){
                            diseaseSubRiskScreenName1 = template.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk1 = total + " 개중 " + lrisk + "개 위험";
                        }else if(lcnt==1) {
                            diseaseSubRiskScreenName2 = template.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk2 = total + " 개중 " + lrisk + "개 위험";
                        }else if(lcnt==2) {
                            diseaseSubRiskScreenName3 = template.diseaseSubRiskScreenName(sub) + " 위험 유전 요인";
                            totalRisk3 = total + " 개중 " + lrisk + "개 위험";
                        }
                        lcnt++;
                    }   //두번째 for문

                }   //첫번째 for문
                JSONObject jo = new JSONObject();
                jo.put("rowMap", rowMap);
                riskList.add(jo.get("rowMap").toString());

                //chart
                JSONObject chartJo = new JSONObject();
                chartJo.put("chartMap", chartMap);
                chartList.add(chartJo.get("chartMap").toString());

                JSONObject chartJo1 = new JSONObject();
                chartJo1.put("chartMap1", chartMap1);
                chartList1.add(chartJo1.get("chartMap1").toString());

                JSONObject chartJo2 = new JSONObject();
                chartJo2.put("chartMap2", chartMap2);
                chartList2.add(chartJo2.get("chartMap2").toString());

                JSONObject chartJo3 = new JSONObject();
                chartJo3.put("chartMap3", chartMap3);
                chartList3.add(chartJo3.get("chartMap3").toString());

                JSONObject chartJo4 = new JSONObject();
                chartJo4.put("chartMap4", chartMap4);
                chartList4.add(chartJo4.get("chartMap4").toString());

                reportDataSet.riskList = new JSONArray(riskList);
                reportDataSet.tableList = new JSONArray(tableList);
                reportDataSet.chartList = new JSONArray(chartList);
                reportDataSet.chartList1 = new JSONArray(chartList1);
                reportDataSet.chartList2 = new JSONArray(chartList2);
                reportDataSet.chartList3 = new JSONArray(chartList3);
                reportDataSet.chartList4 = new JSONArray(chartList4);
            }
//            System.out.println("지놈스크린 tableList 좌측  =================> " + tableList);
//            System.out.println("지놈스크린 chartList 좌측  =================> " + chartList);
//            System.out.println("지놈스크린 chartList1 좌측  =================> " + chartList1);
//            System.out.println("지놈스크린 chartList2 좌측  =================> " + chartList2);
//            System.out.println("지놈스크린 chartList3 좌측  =================> " + chartList3);
//            System.out.println("지놈스크린 chartList4 좌측  =================> " + chartList4);
//            System.out.println("지놈스크린 riskList 우측  =================> " + riskList);
//            System.out.println("+++++++++++++++++++++++++++++ end +++++++++++++++++++++++++++++++++++++++++++++++++++++++" );

            //검사결과1 결과해석
            String interpretation1 ="";
            String interpretation2 ="";
            String interpretation3 ="";

            if(temp_interpretation1 != null){
                String temp = "";
                int cnt = 0;
                for(String interpretation: temp_interpretation1) {
                    if(cnt==0){
                        temp = interpretation + "\n";
                        interpretation1 += temp;
                    }else if(cnt==1){
                        temp = interpretation + "\n";
                        interpretation2 += temp;
                    }else if(cnt==2){
                        temp = interpretation + "\n";
                        interpretation3 += temp;
                    }
                    cnt++;
                }
            }

            //검사결과1 권고사항
            String recommendation1 ="";
            if(temp_recommendations1 != null){
                String temp = "";
                for(String recommendation: temp_recommendations1) {
                    temp = recommendation + "\n";
                    recommendation1 += temp;
                }
            }

            //+++++++++++++++++ 검사결과2 결과해석  ++++++++++++++++++
            List<String> indentList5 =new ArrayList<>();
            if(temp_interpretation2!= null){
                for(String interpretation: temp_interpretation2) {
                    Map<String, Object> rowMap5 = new HashMap<>();
                    if(interpretation != null) {
                        rowMap5.put("num", "-");
                        rowMap5.put("interpretation", interpretation);
                        JSONObject jo5 = new JSONObject();
                        jo5.put("rowMap5", rowMap5);
                        indentList5.add(jo5.get("rowMap5").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList5  =================> " + indentList5);
                reportDataSet.indentList5 = new JSONArray(indentList5);
            }

            //+++++++++++++++++ 검사결과2 권고사항  ++++++++++++++++++
            List<String> indentList6 =new ArrayList<>();
            if(temp_recommendations2!= null){
                for(String recommendation: temp_recommendations2) {
                    Map<String, Object> rowMap6 = new HashMap<>();
                    if(recommendation != null) {
                        rowMap6.put("num", "-");
                        rowMap6.put("recommendation", recommendation);
                        JSONObject jo6 = new JSONObject();
                        jo6.put("rowMap6", rowMap6);
                        indentList6.add(jo6.get("rowMap6").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList6  =================> " + indentList6);
                reportDataSet.indentList6 = new JSONArray(indentList6);
            }

            if(template.riskfactors() != null){
                List<String> riskList2 =new ArrayList<>();
                for(int i  = 0; i < template.riskfactors().length; i++) {
                    Map<String, Object> riskMap = new HashMap<>();
                    RiskScreenTemplate.RiskFactor risk = template.riskfactors()[i];

                    riskMap.put("riskName", template.toString(risk));
                    riskMap.put("riskValue", template.risk(risk.risk()));

                    JSONObject ro = new JSONObject();
                    ro.put("riskMap", riskMap);
                    riskList2.add(ro.get("riskMap").toString());
                }
                reportDataSet.riskList2 = new JSONArray(riskList2);
                //System.out.println("tobe 지놈스크린 riskList2 : " + riskList2);
            }

            //+++++++++++++++++ 고지혈증 관련용어  ++++++++++++++++++
            List<String> indentList7 =new ArrayList<>();
            if(templateN088.lblGuideTerms()!= null){
                for(String term: templateN088.lblGuideTerms()) {
                    Map<String, Object> rowMap7 = new HashMap<>();
                    if(term != null) {
                        rowMap7.put("num", "-");
                        rowMap7.put("term", term);
                        JSONObject jo7 = new JSONObject();
                        jo7.put("rowMap7", rowMap7);
                        indentList7.add(jo7.get("rowMap7").toString());
                    }
                }
                //System.out.println("지놈스크린 indentList7  =================> " + indentList7);
                reportDataSet.indentList7 = new JSONArray(indentList7);
            }

            //+++++++++++++++++ 참고논문  ++++++++++++++++++
            List<String> indentList8 =new ArrayList<>();
            int n = template.referencesRiskScreen().length;

            if(template.referencesRiskScreen()!= null){
                for(int i = 0; i <= template.referencesRiskScreen().length/2; ++i) {
                    Map<String, Object> rowMap8 = new HashMap<>();

                    rowMap8.put("num1", (i+1) + ".");
                    rowMap8.put("indent1", template.referencesRiskScreen()[i].text());
                    if(n/2+i+1 < template.referencesRiskScreen().length) {
                        rowMap8.put("num2", (n/2+i+2) + ".");
                        rowMap8.put("indent2", template.referencesRiskScreen()[n/2+i+1].text());
                    }

                    JSONObject jo8 = new JSONObject();
                    jo8.put("rowMap8", rowMap8);
                    indentList8.add(jo8.get("rowMap8").toString());

                }
                //System.out.println("지놈스크린 indentList8  =================> " + indentList8);
                reportDataSet.indentList8 = new JSONArray(indentList8);
            }

            //+++++++++++ 검사유전자별 임상적 의미 ++++++++++++++++
            List<RiskScreenTemplate.GeneRiskScreen> genes3 = Arrays.stream(template.riskscreens())
                    .map(RiskScreenTemplate.DiseaseRiskScreen::subs).flatMap(Arrays::stream)
                    .map(RiskScreenTemplate.DiseaseSubRiskScreen::genes).flatMap(Arrays::stream)
                    .filter(g->g.tier() == RiskScreenTemplate.Tier.Tier3)
                    .distinct().sorted()
                    .collect(Collectors.toList());

            List<String> riskTier3 =new ArrayList<>();
            for(int i = 0; i < genes3.size(); ++i) {
                Map<String, Object> riskTierMap3 = new HashMap<>();
                riskTierMap3.put("geneName", genes3.get(i).name());

                JSONObject jo3 = new JSONObject();
                jo3.put("riskTierMap3", riskTierMap3);
                riskTier3.add(jo3.get("riskTierMap3").toString());
            }
            reportDataSet.riskTier3 = new JSONArray(riskTier3);
            //System.out.println("riskTier3 =======================> " + riskTier3);

            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());

//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());
                tpMap.put("lblSummaryInfoRiskScreen", template.lblSummaryInfoRiskScreen());

                //+++++++++++검사결과 요약+++++++++++++++++++
                tpMap.put("riskName1", riskName1);
                tpMap.put("riskName2", riskName2);
                tpMap.put("interpretation1", interpretation1);       //검사결과1  결과해석1(들여쓰기)
                tpMap.put("interpretation2", interpretation2);       //검사결과1  결과해석2(들여쓰기)
                tpMap.put("interpretation3", interpretation3);       //검사결과1  결과해석3(들여쓰기)
                tpMap.put("recommendation1", recommendation1);       //검사결과1  권고사항(들여쓰기)
                tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());

                //검사결과 좌측 표 및 차트
                tpMap.put("diseaseSubRiskScreenName1", diseaseSubRiskScreenName1);
                tpMap.put("diseaseSubRiskScreenName2", diseaseSubRiskScreenName2);
                tpMap.put("diseaseSubRiskScreenName3", diseaseSubRiskScreenName3);
                tpMap.put("totalRisk1", totalRisk1);
                tpMap.put("totalRisk2", totalRisk2);
                tpMap.put("totalRisk3", totalRisk3);
                tpMap.put("lblLifestyleResultHeader", template.lblLifestyleResultHeader(riskDto));

                //riskScreeen 결과 컬러
                String riskColor = "";
                if(template.isLifestyleResultPositive(riskDto)) riskColor = "A";        //컬러는 구분값에 의한 mysuit에서 정의 #AD1742 -- 미표준
                else riskColor = "P";                                                   //컬러는 구분값에 의한 mysuit에서 정의 #274374 -- 표준

                if(riskColor != ""){
                    tpMap.put("riskColor", riskColor);
                }
                System.out.println("riskColor : " + riskColor);
                tpMap.put("lblLifestyleResultValue", template.lblLifestyleResultValue(riskDto));
                tpMap.put("lblGuideDietInfo", template.lblGuideDietInfo());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","기창석");
            mapParams.get("testDto").put("reviewer","설창안");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴2 end ++++++++++++++++++++++++++++++++++++++

    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴3 N089(빨간색) start ++++++++++++++++++++++++++++++++++++++
    //N089, J019, N075, N112, N185
    private ReportDataSet genomeScreenToMap3(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN089KoKr template;
            GenomeScreenResourceN089KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN089KoKr(testInfo, doc);
            template = new GenomeScreenTemplateN089KoKr(resource, testInfo);
            var templateN089 = (GenomeScreenTemplateN089)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {

                            var gene = sub.genes()[i];

                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap3 sub : " + sub);
//                            System.out.println("genomeScreenToMap3 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap3 geneName : " + gene);
//                            System.out.println("genomeScreenToMap3 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("엘러스_단로스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("마르판_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A2");
                            }else if("로이_디에츠_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A3");
                            }else if("가족성_흉부대동맥류와_박리증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A4");

                            }else if("카테콜아민성_다형성_심실성_빈맥".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("심장_긴간격_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B2");
                            }else if("브루가다_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B3");


                            }else if("비후성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("확장성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C2");
                            }else if("파브리병".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C3");
                            }else if("부정맥_유발성_우심실_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C4");
                            }else if("애머리_드라이푸스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C5");



                            }else if("가족성_고콜레스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("고호모시스테인혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D2");


                            }else if("동맥비틀림증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen3 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");


                            if("흉부대동맥류와_박리증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유전성_부정맥".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("유전성_심근병증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("고콜레스테롤혈증_및_혈전증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("동맥비틀림증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }
                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                //System.out.println("genomeScreen geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", templateN089.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", templateN089.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", templateN089.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }

            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","기창석");
            mapParams.get("testDto").put("reviewer","설창안");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴3 end  ++++++++++++++++++++++++++++++++++++++

    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴4 ON089(빨간색) start ++++++++++++++++++++++++++++++++++++++
    //ON089 영문
    private ReportDataSet genomeScreenToMap4(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());


            GenomeScreenTemplateN089EnUs template;
            GenomeScreenResourceN089EnUs resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN089EnUs(doc);
            template = new GenomeScreenTemplateN089EnUs(resource, testInfo);
            //var templateN089 = (GenomeScreenTemplateN089)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {

                            var gene = sub.genes()[i];

                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap3 sub : " + sub);
//                            System.out.println("genomeScreenToMap3 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap3 geneName : " + gene);
//                            System.out.println("genomeScreenToMap3 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("엘러스_단로스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("마르판_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A2");
                            }else if("로이_디에츠_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A3");
                            }else if("가족성_흉부대동맥류와_박리증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A4");

                            }else if("카테콜아민성_다형성_심실성_빈맥".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("심장_긴간격_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B2");
                            }else if("브루가다_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B3");

                            }else if("비후성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("확장성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C2");
                            }else if("파브리병".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C3");
                            }else if("부정맥_유발성_우심실_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C4");
                            }else if("애머리_드라이푸스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C5");



                            }else if("가족성_고콜레스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("고호모시스테인혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D2");


                            }else if("동맥비틀림증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen4 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");


                            if("흉부대동맥류와_박리증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유전성_부정맥".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("유전성_심근병증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("고콜레스테롤혈증_및_혈전증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("동맥비틀림증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }
                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen4 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                //System.out.println("genomeScreen4 geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린4 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린4 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린4 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }

            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", "The test result of " +dto.patientName());
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","기창석");
            mapParams.get("testDto").put("reviewer","설창안");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴4 end  ++++++++++++++++++++++++++++++++++++++


    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴5 N185(빨간색) start ++++++++++++++++++++++++++++++++++++++
    //N185
    private ReportDataSet genomeScreenToMap5(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN185KoKr template;
            GenomeScreenResourceN089KoKr resource = null;


            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN089KoKr(testInfo, doc);
            template = new GenomeScreenTemplateN185KoKr(resource, testInfo);
            //var templateN185 = (GenomeScreenTemplateN185)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {

                            var gene = sub.genes()[i];

                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

                            System.out.println("genomeScreenToMap5 sub : " + sub);
                            System.out.println("genomeScreenToMap5 subName : " + template.diseaseSubName(sub));
                            System.out.println("genomeScreenToMap5 geneName : " + gene);
                            System.out.println("genomeScreenToMap5 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("엘러스_단로스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("마르판_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A2");
                            }else if("로이_디에츠_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A3");
                            }else if("가족성_흉부대동맥류와_박리증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A4");

                            }else if("카테콜아민성_다형성_심실성_빈맥".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("심장_긴간격_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B2");
                            }else if("브루가다_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B3");


                            }else if("비후성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("확장성_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C2");
                            }else if("파브리병".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C3");
                            }else if("부정맥_유발성_우심실_심근병증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C4");
                            }else if("애머리_드라이푸스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C5");



                            }else if("가족성_고콜레스테롤혈증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("고호모시스테인혈전증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D2");


                            }else if("동맥비틀림증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                System.out.println("genomeScreen5 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

                            System.out.println("");
                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));

                            System.out.println("disease ======================> " + disease);
                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
                            System.out.println("    subName ======================> " + sub);
                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
                            System.out.println("        geneName ======================> " + gene);
                            System.out.println("");


                            if("흉부대동맥류와_박리증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유전성_부정맥".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("유전성_심근병증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("고콜레스테롤혈증_및_혈전증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("동맥비틀림증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }
                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                System.out.println("genomeScreen5 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                System.out.println("genomeScreen5 geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
            System.out.println("지놈스크린5 Tier1  =================> " + Tier1);
            System.out.println("지놈스크린5 Tier2  =================> " + Tier2);
            System.out.println("지놈스크린5 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }

            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());




            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","기창석");
            mapParams.get("testDto").put("reviewer","설창안");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴5 N185(빨간색) end ++++++++++++++++++++++++++++++++++++++


    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴6 N090(연한녹색) start ++++++++++++++++++++++++++++++++++++++
    //N090, J018
    private ReportDataSet genomeScreenToMap6(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN090KoKr template;
            GenomeScreenResourceN090KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN090KoKr(doc);
            template = new GenomeScreenTemplateN090KoKr(resource, testInfo);
            var templateN090 = (GenomeScreenTemplateN090)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //++++++++++++++++++ 유전자 정보 +++++++++++++++++
            List<String> variantArr =new ArrayList<>();
            var values = new LinkedList<GenomeScreenDto.Variant>();
            for(var disease: template.diseases()) for(var sub: disease.subs()) for(var gene: sub.genes()) if(dto.variants().containsKey(gene)) {
                var variants = dto.variants().get(gene);
                for(var variant: variants) if(!values.contains(variant)) values.add(variant);
            }
            for(var variant: values) {
                Map<String, Object> arowMap = new HashMap<>();
                arowMap.put("gene", variant.gene());
                arowMap.put("dnaChange", variant.dnaChange());
                arowMap.put("predictedAa", variant.predictedAa());
                arowMap.put("zygosity",variant.zygosity());
                arowMap.put("clazz", variant.clazz());

                JSONObject jo = new JSONObject();
                jo.put("arowMap", arowMap);
                variantArr.add(jo.get("arowMap").toString());
            }
            //System.out.println("genomeScreen6 variantArrList  =================> " + variantArr);
            reportDataSet.variantArr = new JSONArray(variantArr);


            List<String> variantArr2 =new ArrayList<>();
            for(var disease: template.diseases()) {
                L:for (var sub : disease.subs()) {
                    if (dto.diseases().containsKey(sub)) {
                        for (var gene : sub.genes()) {
                            if (dto.diseases().get(sub).get(gene)) {
                                Map<String, Object> drowMap = new HashMap<>();
                                drowMap.put("lblPositiveDisease", template.lblPositiveDisease());
                                drowMap.put("lblPositiveDiseaseInfo", template.lblPositiveDiseaseInfo());
                                drowMap.put("diseaseSubName", template.diseaseSubName(sub));
                                drowMap.put("diseaseSubReference", template.diseaseSubReference(sub));
                                drowMap.put("diseaseSubInfo", template.diseaseSubInfo(sub));

//                                System.out.println("지놈스크린패턴6");
//                                System.out.println("lblPositiveDisease : " + template.lblPositiveDisease());
//                                System.out.println("lblPositiveDiseaseInfo : " + template.lblPositiveDiseaseInfo());
//                                System.out.println("diseaseSubName : " + template.diseaseSubName(sub));
//                                System.out.println("diseaseSubReference : " + template.diseaseSubReference(sub));
//                                System.out.println("diseaseSubInfo : " + template.diseaseSubInfo(sub));
//                                System.out.println("");

                                JSONObject djo = new JSONObject();
                                djo.put("drowMap", drowMap);
                                variantArr2.add(djo.get("drowMap").toString());
                                continue L;
                            }
                        }
                    }
                }
            }
            //System.out.println("genomeScreen6 variantArrList2  =================> " + variantArr2);
            reportDataSet.variantArr2 = new JSONArray(variantArr2);







            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {
                            var gene = sub.genes()[i];
                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap6 sub : " + sub);
//                            System.out.println("genomeScreenToMap6 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap6 geneName : " + gene);
//                            System.out.println("genomeScreenToMap6 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("유방암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("난소암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("전립선암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }else if("위암".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "F1");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G1");
                            }else if("린치_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "H1");

                            }else if("가족성_선종성_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I1");
                            }else if("MUTYH_연관_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I2");
                            }else if("연소성_용종증_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I3");

                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "J1");

                            }else if("제1형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K1");
                            }else if("제2형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K2");

                            }else if("PTEN_과오종_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "L1");
                            }else if("망막모세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "M1");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "N1");
                            }else if("결절성_경화증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "O1");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "P1");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "Q1");
                            }

                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen6 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                //System.out.println("");
                //System.out.println("genomescreen6 geneList2 ===============================================================");
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유방암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("난소암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("전립선암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }


                            else if("유전성_미만성_위암".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "F");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "G");
                            }else if("린치_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "H");


                            }else if("용종증_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "I");
                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "J");
                            }else if("다발성_내분비선종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "K");
                            }else if("PTEN_과오종_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "L");
                            }else if("망막모세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "M");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "N");
                            }

                            else if("결절성_경화증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "O");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "P");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "Q");
                            }


                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen6 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                //System.out.println("genomeScreen6 geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", templateN090.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", templateN090.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", templateN090.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린6 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린6 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린6 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }



            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴6 N090(연한녹색) end ++++++++++++++++++++++++++++++++++++++


    //+++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴7 N074(연한녹색) start ++++++++++++++++++++++++++++++++++++++
    //N074
    private ReportDataSet genomeScreenToMap7(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());


            GenomeScreenTemplateN074KoKr template;
            GenomeScreenResourceN090KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN090KoKr(doc);
            template = new GenomeScreenTemplateN074KoKr(resource, testInfo);
            var templateN074 = (GenomeScreenTemplateN074)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //++++++++++++++++++ 유전자 정보 +++++++++++++++++
            List<String> variantArr =new ArrayList<>();
            var values = new LinkedList<GenomeScreenDto.Variant>();
            for(var disease: template.diseases()) for(var sub: disease.subs()) for(var gene: sub.genes()) if(dto.variants().containsKey(gene)) {
                var variants = dto.variants().get(gene);
                for(var variant: variants) if(!values.contains(variant)) values.add(variant);
            }
            for(var variant: values) {
                Map<String, Object> arowMap = new HashMap<>();
                arowMap.put("gene", variant.gene());
                arowMap.put("dnaChange", variant.dnaChange());
                arowMap.put("predictedAa", variant.predictedAa());
                arowMap.put("zygosity",variant.zygosity());
                arowMap.put("clazz", variant.clazz());

                JSONObject jo = new JSONObject();
                jo.put("arowMap", arowMap);
                variantArr.add(jo.get("arowMap").toString());
            }
            //System.out.println("genomeScreen7 variantArrList  =================> " + variantArr);
            reportDataSet.variantArr = new JSONArray(variantArr);


            List<String> variantArr2 =new ArrayList<>();
            for(var disease: template.diseases()) {
                L:for (var sub : disease.subs()) {
                    if (dto.diseases().containsKey(sub)) {
                        for (var gene : sub.genes()) {
                            if (dto.diseases().get(sub).get(gene)) {
                                Map<String, Object> drowMap = new HashMap<>();
                                drowMap.put("lblPositiveDisease", template.lblPositiveDisease());
                                drowMap.put("lblPositiveDiseaseInfo", template.lblPositiveDiseaseInfo());
                                drowMap.put("diseaseSubName", template.diseaseSubName(sub));
                                drowMap.put("diseaseSubReference", template.diseaseSubReference(sub));
                                drowMap.put("diseaseSubInfo", template.diseaseSubInfo(sub));

//                                System.out.println("지놈스크린패턴7");
//                                System.out.println("lblPositiveDisease : " + template.lblPositiveDisease());
//                                System.out.println("lblPositiveDiseaseInfo : " + template.lblPositiveDiseaseInfo());
//                                System.out.println("diseaseSubName : " + template.diseaseSubName(sub));
//                                System.out.println("diseaseSubReference : " + template.diseaseSubReference(sub));
//                                System.out.println("diseaseSubInfo : " + template.diseaseSubInfo(sub));
//                                System.out.println("");

                                JSONObject djo = new JSONObject();
                                djo.put("drowMap", drowMap);
                                variantArr2.add(djo.get("drowMap").toString());
                                continue L;
                            }
                        }
                    }
                }
            }

            //System.out.println("genomeScreen7 variantArrList2  =================> " + variantArr2);
            reportDataSet.variantArr2 = new JSONArray(variantArr2);







            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {

                            var gene = sub.genes()[i];

                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap7 sub : " + sub);
//                            System.out.println("genomeScreenToMap7 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap7 geneName : " + gene);
//                            System.out.println("genomeScreenToMap7 value1 : " + dto.diseases());
//                            System.out.println("genomeScreenToMap7 value2 : " + dto.diseases().get(sub));

                            boolean value = false;
                            if(dto.diseases().get(sub) != null){
                                value = dto.diseases().get(sub).get(sub.genes()[i]);
                            }else{
                                value = false;
                            }
                            //System.out.println("genomeScreenToMap7 value3 : " + value);
                            rowMap.put("isImg", value);

                            if(value == true){
                                System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("유방암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("난소암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("전립선암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }else if("위암".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "F1");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G1");
                            }else if("린치_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "H1");

                            }else if("가족성_선종성_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I1");
                            }else if("MUTYH_연관_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I2");
                            }else if("연소성_용종증_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I3");

                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "J1");

                            }else if("제1형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K1");
                            }else if("제2형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K2");

                            }else if("PTEN_과오종_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "L1");
                            }else if("망막모세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "M1");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "N1");
                            }else if("결절성_경화증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "O1");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "P1");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "Q1");
                            }

                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen7 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                System.out.println("");
                //System.out.println("genomescreen7 geneList2 ===============================================================");
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유방암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("난소암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("전립선암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }


                            else if("유전성_미만성_위암".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "F");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "G");
                            }else if("린치_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "H");


                            }else if("용종증_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "I");
                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "J");
                            }else if("다발성_내분비선종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "K");
                            }else if("PTEN_과오종_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "L");
                            }else if("망막모세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "M");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "N");
                            }

                            else if("결절성_경화증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "O");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "P");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "Q");
                            }


                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen7 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

//            System.out.println("TOBE 지놈스크린 패턴7  template.diseases() ============> " + template.diseases().length);
//            System.out.println("TOBE 지놈스크린 패턴7 genes.size() ============> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();

            for(int i = 0; i < idx2; ++i) {
                var gene1 = genes.get(i);
                var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;



                Map<String, Object> rowMap3 = new HashMap<>();
                rowMap3.put("geneName1", gene1.name());
                rowMap3.put("genetranscript1", gene1.transcript());

                if(gene2!=null) {
                    rowMap3.put("geneName2", gene2.name());
                    rowMap3.put("genetranscript2", gene2.transcript());
                }
                if(gene3!=null) {
                    rowMap3.put("geneName3", gene3.name());
                    rowMap3.put("genetranscript3", gene3.transcript());
                }
                JSONObject jo3 = new JSONObject();
                jo3.put("rowMap3", rowMap3);
                geneList3.add(jo3.get("rowMap3").toString());
            }
            //System.out.println("genomeScreen7 geneList3  =================> " + geneList3);
            reportDataSet.geneList3 = new JSONArray(geneList3);


            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", templateN074.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", templateN074.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", templateN074.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린7 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린7 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린7 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }



            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴7 N074(연한녹색) end ++++++++++++++++++++++++++++++++++++++




    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴8 ON090(연한녹색) start ++++++++++++++++++++++++++++++++++++++
    //ON090 영문
    private ReportDataSet genomeScreenToMap8(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN090EnUs template;
            GenomeScreenResourceN090EnUs resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN090EnUs(doc);
            template = new GenomeScreenTemplateN090EnUs(resource, testInfo);
            //var templateN090 = (GenomeScreenTemplateN090)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }


            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {
                            var gene = sub.genes()[i];
                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap6 sub : " + sub);
//                            System.out.println("genomeScreenToMap6 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap6 geneName : " + gene);
//                            System.out.println("genomeScreenToMap6 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("유방암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }else if("난소암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "C1");
                            }else if("전립선암_감수성".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "D1");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "E1");
                            }else if("위암".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "F1");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "G1");
                            }else if("린치_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "H1");

                            }else if("가족성_선종성_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I1");
                            }else if("MUTYH_연관_용종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I2");
                            }else if("연소성_용종증_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "I3");

                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "J1");

                            }else if("제1형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K1");
                            }else if("제2형_다발성_내분비선종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "K2");

                            }else if("PTEN_과오종_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "L1");
                            }else if("망막모세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "M1");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "N1");
                            }else if("결절성_경화증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "O1");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "P1");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "Q1");
                            }

                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen8 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                //System.out.println("");
                //System.out.println("genomescreen6 geneList2 ===============================================================");
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("유방암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }else if("난소암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "C");
                            }else if("전립선암_감수성".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "D");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "E");
                            }


                            else if("유전성_미만성_위암".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "F");
                            }else if("포이츠_제거스_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "G");
                            }else if("린치_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "H");


                            }else if("용종증_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "I");
                            }else if("폰히펠_린다우_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "J");
                            }else if("다발성_내분비선종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "K");
                            }else if("PTEN_과오종_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "L");
                            }else if("망막모세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "M");
                            }else if("유전성_부신경절종_갈색세포종".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "N");
                            }

                            else if("결절성_경화증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "O");
                            }else if("WT1_연관_윌름스_종양".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "P");
                            }else if("제2형_신경섬유종증".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "Q");
                            }


                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen8 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                //System.out.println("genomeScreen8 geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", template.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린8 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린8 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린8 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }



            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", "The test result of " +dto.patientName());
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴8 ON090(연한녹색) end ++++++++++++++++++++++++++++++++++++++



    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴9 N101(청녹색) start ++++++++++++++++++++++++++++++++++++++
    private ReportDataSet genomeScreenToMap9(Object oTestInfo, Object oDto) {
        ReportDataSet reportDataSet = new ReportDataSet();
        com.gcgenome.lims.test.genomescreen.TestInfo testInfo = (com.gcgenome.lims.test.genomescreen.TestInfo) oTestInfo;
        com.greencross.lims.report.genomescreen.GenomeScreenDto  dto = (com.greencross.lims.report.genomescreen.GenomeScreenDto) oDto;
        //com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto riskDto = (com.greencross.lims.report.genomescreen.GenomeScreenWithRiskScreenDto) oDto;

        try {
            JSONObject reqParams = new JSONObject();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> testInfoMap = testInfoMapSetGenomescreen( testInfo.code(), testInfo.name(), testInfo.i18n()
                    ,testInfo.summaryCode(), testInfo.interpretationCode(), testInfo.isNationalInsuranceTest());

            GenomeScreenTemplateN101KoKr template;
            GenomeScreenResourceN101KoKr resource = null;

            PDDocument doc = new PDDocument(); // 리소스 생성용 더미 문서
            resource = new GenomeScreenResourceN101KoKr(doc);
            template = new GenomeScreenTemplateN101KoKr(resource, testInfo);
            var templateN101 = (GenomeScreenTemplateN101)template;

            //발견, 미발견시 체크 이미지 get
            PDImageXObject exImg = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            exImg = resource.imgCheck();
            if(exImg != null) {
                BufferedImage bufferedImage = exImg.getImage();
                ImageIO.write(bufferedImage, "png", baos); // "jpg" 또는 "png"
            }

            //+++++++++++++++++++++ 검사결과 상세 및 연관질환정보  +++++++++++++
            List<String> geneList =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap = new HashMap<>();

                        for(int i=0; i < sub.genes().length; ++i ) {
                            var gene = sub.genes()[i];
                            rowMap.put("subName", template.diseaseSubName(sub));
                            rowMap.put("geneName", gene);

//                            System.out.println("genomeScreenToMap9 sub : " + sub);
//                            System.out.println("genomeScreenToMap9 subName : " + template.diseaseSubName(sub));
//                            System.out.println("genomeScreenToMap9 geneName : " + gene);
//                            System.out.println("genomeScreenToMap9 value : " + dto.diseases().get(sub).get(sub.genes()[i]));

                            boolean value = dto.diseases().get(sub).get(sub.genes()[i]);
                            rowMap.put("isImg", value);

                            if(value == true){
                                //System.out.println("존재");
                                rowMap.put("exImg", "V");                       //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImg", baos.toByteArray());      --이미지방식
                            } else {
                                //System.out.println("미존재");
                                rowMap.put("exImgNo", "V");                     //기존 체크 이미지 GET불가로 임의 V로 설정
                                //rowMap.put("exImgNo", baos.toByteArray());    --이미지방식
                            }

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "A1");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(sub))) {
                                rowMap.put("gubun", "B1");
                            }
                            JSONObject jo = new JSONObject();
                            jo.put("rowMap", rowMap);
                            geneList.add(jo.get("rowMap").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen9 geneList  =================> " + geneList);
                reportDataSet.geneList = new JSONArray(geneList);
            }

            //+++++++++++++++++guideDisease++++++++++++++++++
            if(template.guideDisease() != null){
                List<String> indentList =new ArrayList<>();
                for(var guide: template.guideDisease()) {
                    Map<String, Object> rowMap = new HashMap<>();
                    rowMap.put("num", "●");
                    rowMap.put("guide", guide.text());
                    JSONObject jo = new JSONObject();
                    jo.put("rowMap", rowMap);
                    indentList.add(jo.get("rowMap").toString());
                }
                reportDataSet.indentList = new JSONArray(indentList);
            }


            //+++++++++++++++++++++ 질환별 연관 유전자 +++++++++++++ 대분류(disease)까지 포함한 리스트형태
            List<String> geneList2 =new ArrayList<>();
            if(template.diseases() != null && template.diseases().length > 0 ){
                for(var disease: template.diseases()) {

                    for(var sub: disease.subs()) {
                        Map<String, Object> rowMap2 = new HashMap<>();

                        for(var gene: sub.genes()) {
                            rowMap2.put("diseaseName", template.diseaseName(disease) + "\n" + template.diseaseNameScientific(disease));
                            rowMap2.put("subName", template.diseaseSubName(sub) + "\n" + template.diseaseSubNameScientific(sub));
                            rowMap2.put("geneName", gene);

//                            System.out.println("");
//                            System.out.println("tobe template.diseaseSubName(sub) : " + template.diseaseSubName(sub));
//                            System.out.println("tobe template.diseaseName(disease) : " + template.diseaseName(disease));
//
//                            System.out.println("disease ======================> " + disease);
//                            System.out.println("diseaseEng ======================> " + template.diseaseNameScientific(disease));
//                            System.out.println("    subName ======================> " + sub);
//                            System.out.println("    subNameEng ======================> " + template.diseaseSubNameScientific(sub));
//                            System.out.println("        geneName ======================> " + gene);
//                            System.out.println("");

                            if("유전성_유방암_난소암_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "A");
                            }else if("리_프라우메니_증후군".equals(String.valueOf(disease))) {
                                rowMap2.put("gubun", "B");
                            }
                            JSONObject jo2 = new JSONObject();
                            jo2.put("rowMap2", rowMap2);
                            geneList2.add(jo2.get("rowMap2").toString());
                        }
                    }
                }
                //System.out.println("genomeScreen9 geneList2  =================> " + geneList2);
                reportDataSet.geneList2 = new JSONArray(geneList2);
            }



            //+++++++++++++++++검사 결과의 보고 및 한계 ++++++++++++++++++
            if(template.limitations() != null){
                List<String> indentList2 =new ArrayList<>();
                for(var guide: template.limitations()) {
                    Map<String, Object> rowMap2 = new HashMap<>();
                    rowMap2.put("num", "●");
                    rowMap2.put("guide", guide.text());
//                    System.out.println("indentList2 guide ======================> " + guide.text());

                    JSONObject jo2 = new JSONObject();
                    jo2.put("rowMap2", rowMap2);
                    indentList2.add(jo2.get("rowMap2").toString());
                }
                reportDataSet.indentList2 = new JSONArray(indentList2);
            }


            //+++++++ 유전자 별 표준 전사체++++++++++++++++++
            List<GenomeScreenTemplate.Gene> genes = Arrays.stream(template.diseases())
                    .map(d->d.subs()).flatMap(Arrays::stream)
                    .map(d->d.genes()).flatMap(Arrays::stream).distinct().sorted()
                    .collect(Collectors.toList());

            //            System.out.println("tobe genes.size() ===========================> " + genes.size());

            int row = genes.size()/3;
            int idx2 = row;
            if(genes.size()%3 > 0) idx2++;
            int idx3 = idx2+row;
            if(genes.size()%3 > 1) idx3++;

            List<String> geneList3 =new ArrayList<>();
            if(genes.size()>0){
                for(int i = 0; i < idx2; ++i) {
                    var gene1 = genes.get(i);
                    var gene2 = (idx2+i < idx3)?genes.get(idx2+i):null;
                    var gene3 = (idx3+i < genes.size())?genes.get(idx3+i):null;

                    Map<String, Object> rowMap3 = new HashMap<>();
                    if(gene1!=null) {
                        rowMap3.put("geneName1", gene1.name());
                        rowMap3.put("genetranscript1", gene1.transcript());
                    }
                    if(gene2!=null) {
                        rowMap3.put("geneName2", gene2.name());
                        rowMap3.put("genetranscript2", gene2.transcript());
                    }
                    if(gene3!=null) {
                        rowMap3.put("geneName3", gene3.name());
                        rowMap3.put("genetranscript3", gene3.transcript());
                    }
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    geneList3.add(jo3.get("rowMap3").toString());
                }
                //System.out.println("genomeScreen9 geneList3  =================> " + geneList3);
                reportDataSet.geneList3 = new JSONArray(geneList3);
            }

            //+++++++++++++++++++++ 검사 유전자별 임상적 의미 ++++++++++++++++++++++++++++++++++

            List<String> Tier1 =new ArrayList<>();
            List<String> Tier2 =new ArrayList<>();
            List<String> Tier3 =new ArrayList<>();

            for(int i = 0; i < genes.size(); ++i) {
                Map<String, Object> trowMap1 = new HashMap<>();
                Map<String, Object> trowMap2 = new HashMap<>();
                Map<String, Object> trowMap3 = new HashMap<>();

                if (  "Tier1".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap1.put("geneCode", genes.get(i).name());
                    trowMap1.put("geneNameEng", templateN101.clinicalReference(genes.get(i)));
                    trowMap1.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to1 = new JSONObject();
                    to1.put("trowMap1", trowMap1);
                    Tier1.add(to1.get("trowMap1").toString());
                } else if (  "Tier2".equals(  String.valueOf(genes.get(i).tier()))   )  {
                    trowMap2.put("geneCode", genes.get(i).name());
                    trowMap2.put("geneNameEng", templateN101.clinicalReference(genes.get(i)));
                    trowMap2.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to2 = new JSONObject();
                    to2.put("trowMap2", trowMap2);
                    Tier2.add(to2.get("trowMap2").toString());
                } else if ( "Tier3".equals( String.valueOf(genes.get(i).tier())) ) {
                    trowMap3.put("geneCode", genes.get(i).name());
                    trowMap3.put("geneNameEng", templateN101.clinicalReference(genes.get(i)));
                    trowMap3.put("geneNameKor", template.clinicalMeaning(genes.get(i)));
                    JSONObject to3 = new JSONObject();
                    to3.put("trowMap3", trowMap3);
                    Tier3.add(to3.get("trowMap3").toString());
                }
            }
//            System.out.println("지놈스크린9 Tier1  =================> " + Tier1);
//            System.out.println("지놈스크린9 Tier2  =================> " + Tier2);
//            System.out.println("지놈스크린9 Tier3  =================> " + Tier3);
            reportDataSet.Tier1 = new JSONArray(Tier1);
            reportDataSet.Tier2 = new JSONArray(Tier2);
            reportDataSet.Tier3 = new JSONArray(Tier3);



            //+++++++++++++++++참고 문헌 ++++++++++++++++++
            if(template.references() != null){
                List<String> indentList3 =new ArrayList<>();
                int z=1;
                for(var reference: template.references()) {
                    Map<String, Object> rowMap3 = new HashMap<>();
                    rowMap3.put("num", z +".");
                    rowMap3.put("reference", reference.text());
                    JSONObject jo3 = new JSONObject();
                    jo3.put("rowMap3", rowMap3);
                    indentList3.add(jo3.get("rowMap3").toString());
                    z++;
                }
                reportDataSet.indentList3 = new JSONArray(indentList3);
            }




            //+++++++++++++++++ MAP정보 ++++++++++++++++++++++++++++++
            Map<String, Object> tpMap  = new HashMap<>();
            if(dto.patientName() != null) {
                tpMap.put("styleSummary", dto.patientName() + "님의 검사 결과는 다음과 같습니다.");
            }
            if(template != null) {
                tpMap.put("lblSummaryInfo", template.lblSummaryInfo());
                //tpMap.put("guideTest1", template.guideTest()[0].text());
                //tpMap.put("guideTest2", template.guideTest()[1].text());

                tpMap.put("testImg", baos.toByteArray());
//                System.out.println("guideTest1 =======================> " +      template.guideTest()[0].text());
//                System.out.println("guideTest2 =======================> " +      template.guideTest()[1].text());

                tpMap.put("lblSangerIgnored", template.lblSangerIgnored());
                tpMap.put("lblGeneListInfo", template.lblGeneListInfo());
                tpMap.put("lblClinicalMeaningInfo", template.lblClinicalMeaningInfo());

                //+++++++++++검사결과 요약+++++++++++++++++++
                //tpMap.put("lblLifestyleInfo", template.lblLifestyleInfo());
                //tpMap.put("lblLifestyleInfo2", template.lblLifestyleInfo2());
            }
            reportDataSet.tpMap = tpMap;

            //배열 초기화 필요, class정보
            //template = null;

            Map<String, Map<String, Object>> mapParams = mapParams(testInfoMap, dto);
            reqParams.put("testInfo", mapper.writeValueAsString(mapParams.get("testInfo")));
            mapParams.get("testDto").put("summary", dto.summary());
            mapParams.get("testDto").put("inspector","류해인");
            mapParams.get("testDto").put("reporter","설창안");
            mapParams.get("testDto").put("reviewer","이청화");
            mapParams.get("testDto").put("relation",emptyCheckToDash(mapParams.get("testDto").get("relation")));
            reportDataSet.mapParams = mapParams;

            return reportDataSet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //+++++++++++++++++++++++++++++++++++++++++++++++++ 지놈스크린 패턴9 N101(청녹색) end ++++++++++++++++++++++++++++++++++++++





    private static final String VARIANT_TABLE_FORMAT = "%1$-4s%2$-8s%3$-15s%4$-15s%5$-12s%6$-12s%7$-12s\r\n";
    private String variantRows(com.greencross.lims.report.hrd.HrdDto.HrdDtoGeneResult result) {
        StringBuilder variants = new StringBuilder();
        if(result!=null && result.variants()!=null && result.variants().length > 0) {
            for(int i = 0; i < result.variants().length; ++i) {
                com.greencross.lims.report.hrd.HrdDto.HrdVariantResult variant = result.variants()[i];
                variants.append(String.format(VARIANT_TABLE_FORMAT, StringUtils.center(String.valueOf(i+1), 4), StringUtils.center(variant.gene(), 8),
                        StringUtils.center(variant.hgvsc()!=null?variant.hgvsc():variant.dna(), 15),
                        StringUtils.center(variant.hgvsp()!=null?variant.hgvsp():variant.protein(),15),
                        StringUtils.center(variant.vaf()!=null? NumberFormat.getInstance().format(variant.vaf()):"-", 12),
                        StringUtils.center(variant.depth()!=null?NumberFormat.getInstance().format(variant.depth()):"-", 12),
                        StringUtils.center(variant.cosmic(), 12)));
            }
        } else variants.append(StringUtils.center("No identified variant", 74)).append("\r\n");
        return variants.toString();
    }

    private Map<String, Object> testInfoMapSet(
            String code, String title, String panel, String[] methods, String i18n, String limitation, boolean isNationalInsuranceTest
    ) {
        Map<String, Object> testInfoMap = new HashMap<>();
        testInfoMap.put("code", code);
        testInfoMap.put("title", title);
        if (panel != null) {testInfoMap.put("panel", panel);}
        if (methods != null) {
            String str = "";
            for (String sMethod : methods) {
                str += sMethod + "\\n";
            }
            testInfoMap.put("methods", str.substring(0, str.length() - 2));
        }
        testInfoMap.put("i18n", i18n);
        testInfoMap.put("limitation", limitation);
        testInfoMap.put("isNationalInsuranceTest", isNationalInsuranceTest);

        return testInfoMap;
    }

    private Map<String, Object> testInfoMapSet(Object oTestInfo) {
        Map<String, Object> testInfoMap = new HashMap<>();
        String[] infoIds = new String[]{"code", "title", "panel", "methods", "i18n", "limitation", "isNationalInsuranceTest"
                , "name", "specimen", "target", "method", "penetrance", "limitations", "references", "region"
                , "probe", "sequencing", "pipeline", "reference", "lblLimitations", "tier1", "tier2"
                , "referralDefault", "immunotherapyInfo", "qcInfo", "smallVariants", "copyNumberVariants", "fusions", "fusionInfo"
        };
        for(java.lang.reflect.Field f : oTestInfo.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            String underscoreField = f.getName();//CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, f.getName());
            boolean idBool = true;
            for(String id : infoIds) {if(id.equals(underscoreField)) {idBool = false;break;}}
            if(idBool) {continue;}

            Object data = null;
            //System.out.println("underscoreField==============================="+underscoreField);
            try {
                data = f.get(oTestInfo);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }

            if (data != null) {
                if (data.getClass().equals(String.class)) {testInfoMap.put(underscoreField, dataReplace(data.toString()));}
                else if (data.getClass().equals(String[].class)) {
                    String str = "";
                    if ("tier1".equals(underscoreField)) {/** panel GENE LIST 추가 - tier1[]만 사용  */
                        for (String sTier1 : (String[]) data ) {str += sTier1 + ",";}
                        if(str.length() > 1) {
                            testInfoMap.put(underscoreField, str.substring(0, str.length() - 1));
                        } else {
                            testInfoMap.put(underscoreField, "");
                        }
                    } else if("limitations".equals(underscoreField) || "references".equals(underscoreField)) {
                        int i=1;
                        for (String sData : (String[])  data) {str += i+". " + sData + "\\n";i++;}
                        if(str.length() > 2) {
                            testInfoMap.put(underscoreField, str.substring(0, str.length() - 2));
                        } else {
                            testInfoMap.put(underscoreField, "");
                        }
                    } else {
                        for (String sData : (String[]) data) {str += sData + "\\n";}
                        //System.out.println("str ============================ "+str);
                        if(str.length() > 2) {
                            testInfoMap.put(underscoreField, str.substring(0, str.length() - 2));
                        } else {
                            testInfoMap.put(underscoreField, "");
                        }
                    }
                } else {
                    testInfoMap.put(underscoreField, data);
                }
            }
        }
        return testInfoMap;
    }


    private Map<String, Object> testInfoMapSetGenomescreen(
            String code, String name, String i18n, String summaryCode, String interpretationCode, boolean isNationalInsuranceTest) {
        Map<String, Object> testInfoMap = new HashMap<>();
        testInfoMap.put("code", code);
        testInfoMap.put("name", name);
        testInfoMap.put("i18n", i18n);
        testInfoMap.put("summaryCode", summaryCode);
        testInfoMap.put("interpretationCode", interpretationCode);
        testInfoMap.put("isNationalInsuranceTest", isNationalInsuranceTest);
        return testInfoMap;
    }

    private Object testDtoSet(Object oTestDto) {
        for(java.lang.reflect.Field f : oTestDto.getClass().getDeclaredFields()) {
            f.setAccessible(true);Object data;
            try {
                data = f.get(oTestDto);
                if (data != null && data.getClass().equals(String.class)) {f.set(oTestDto, dataReplace(data.toString()));}
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return oTestDto;
    }

    private String dataReplace(String data) {
        return data.toString().replaceAll(",","，").replaceAll("\n","∏");
    }

    private Map<String, Object> reportMapSet(String resultText, String reference, String omimDisease, String abbreviation, String interpretation) {
        Map<String, Object> reportMap = new HashMap<>();
        reportMap.put("resultText", resultText);
        reportMap.put("reference", reference);
        reportMap.put("omimDisease", omimDisease);
        reportMap.put("abbreviation","Abbreviations : " +  abbreviation);
        reportMap.put("interpretation",interpretation);
        return reportMap;
    }

    private Variant variantSet(String gene, String dnaChange, String predictedAa, String zygosity, String omim, String inherit, String clazz) {
        Variant variant = new Variant();
        variant.gene = gene;
        variant.dnaChange =  dnaChange;
        variant.predictedAa = predictedAa;
        variant.zygosity = zygosity;
        variant.omim = omim;
        variant.inherit = inherit;
        variant.clazz = clazz;
        return variant;
    }

    private N159Dto.Variant variantSet_N159(String gene, String dnaChange, String predictedAa, double vaf, int depth, String cosmic, String tier) {
        N159Dto.Variant variant = new N159Dto.Variant();
        variant.gene(gene);
        variant.dnaChange(dnaChange);
        variant.predictedAa(predictedAa);
        variant.vaf(vaf);
        variant.depth(depth);
        variant.cosmic(cosmic);
        variant.tier(tier);
        return variant;
    }

    private List<String> variantList(Variant[] variants, String mapName) {
        List<String> variantsList = null;
        try {
            String variantYn = "N";
            Map<String, Object> variantMap = new HashMap<>();
            if(variants != null) {
                variantsList = new ArrayList<>();
                for (int i = 0; i < variants.length; i++) {
                    if(variants.length == 0) {
                        if(variants[0] == null) {break;}
                        else {if(variants[0].gene == null || variants[0].gene == "") {break;}}
                    }
                    variantYn = "Y";
                    variantMap.putAll(variantMapSet(variants[i].gene, variants[i].dnaChange, variants[i].predictedAa,
                            variants[i].zygosity, variants[i].omim, variants[i].inherit, variants[i].clazz));
                    JSONObject jo = new JSONObject();
                    jo.put("variantMap"+mapName, variantMap);
                    //System.out.println("jo variantMap ==================================" + jo.get("variantMap").toString());
                    variantsList.add(jo.get("variantMap"+mapName).toString());
                }
            }
            if(variantYn == "N") {
                variantsList = variantNullList(mapName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return variantsList;
    }

    private List<String> variantList_N159(N159Dto.Variant[] variants, String mapName) {
        List<String> variantsList = null;
        try {
            String variantYn = "N";
            Map<String, Object> variantMap = new HashMap<>();
            if(variants != null) {
                variantsList = new ArrayList<>();
                for (int i = 0; i < variants.length; i++) {
                    if(variants.length == 0) {
                        if(variants[0] == null) {break;}
                        else {if(variants[0].gene() == null || variants[0].gene() == "") {break;}}
                    }
                    variantYn = "Y";
                    variantMap.putAll(variantMapSet_N159(variants[i].gene(), variants[i].dnaChange(), variants[i].predictedAa(),
                            variants[i].vaf(), variants[i].depth(), variants[i].cosmic(), variants[i].tier()));
                    JSONObject jo = new JSONObject();
                    jo.put("variantMap"+mapName, variantMap);
                    //System.out.println("jo variantMap ==================================" + jo.get("variantMap").toString());
                    variantsList.add(jo.get("variantMap"+mapName).toString());
                }
            }
            if(variantYn == "N") {
                variantsList = variantNullList(mapName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return variantsList;
    }

    private List<String> variantNullList(String mapName) {
        List<String> variantsList = new ArrayList<>();
        try {
            String variantYn = "N";
            Map<String, Object> variantMap = new HashMap<>();
            variantMap.put("gene", "No disease-related variant");
            JSONObject jo = new JSONObject();
            jo.put("variantMap"+mapName, variantMap);
            variantsList.add(jo.get("variantMap"+mapName).toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return variantsList;
    }

    private List<String> variantNullList_solid(String mapName) {
        List<String> variantsList = new ArrayList<>();
        try {
            String variantYn = "N";
            Map<String, Object> variantMap = new HashMap<>();
            variantMap.put("tier", "No variant");
            JSONObject jo = new JSONObject();
            jo.put("variantMap"+mapName, variantMap);
            variantsList.add(jo.get("variantMap"+mapName).toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return variantsList;
    }

    private Map<String, Object> variantMapSet(String gene, String dnaChange, String predictedAa, String zygosity, String omim, String inherit, String clazz) {
        Map<String, Object> variantMap = new HashMap<>();
        variantMap.put("gene", gene);
        variantMap.put("dnaChange", dnaChange);
        variantMap.put("predictedAa", predictedAa);
        variantMap.put("zygosity", zygosity);
        variantMap.put("omim", omim);
        variantMap.put("inherit", inherit);
        variantMap.put("clazz", clazz);
        //System.out.println("variantMap ==================================" + variantMap);
        return variantMap;
    }

    private Map<String, Object> variantMapSet_N159(String gene, String dnaChange, String predictedAa, double vaf, int depth, String cosmic, String tier) {
        Map<String, Object> variantMap = new HashMap<>();
        variantMap.put("gene", gene);
        variantMap.put("dnaChange", dnaChange);
        variantMap.put("predictedAa", predictedAa);
        variantMap.put("vaf", vaf);
        variantMap.put("depth", depth);
        variantMap.put("cosmic", cosmic);
        variantMap.put("tier", tier);
        //System.out.println("variantMap ==================================" + variantMap);
        return variantMap;
    }

    private Map<String, Object> mlpaResultMapSet(String result, String exons, String zygosity, String delDup) {
        Map<String, Object> reportMap = new HashMap<>();
        reportMap.put("result", result);
        reportMap.put("exons", exons);
        reportMap.put("zygosity", zygosity);
        reportMap.put("delDup",delDup);
        return reportMap;
    }

    private Map<String, Object> objectMapSet(Object objData) {
        Map<String, Object> objMap = new HashMap<>();
        for(java.lang.reflect.Field f : objData.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            String underscoreField = f.getName();
            Object data = null;
            System.out.println("objData underscoreField==============================="+underscoreField);
            try {
                data = f.get(objData);
                if (data != null && data.getClass().equals(String.class)) {objMap.put(underscoreField, dataReplace(data.toString()));}
                else {objMap.put(underscoreField, data);}
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return objMap;
    }

    public Map<String, Object> toMapTestData(String testData) throws Exception {
        try {
            //System.out.println("toMapTestData ==================================" + testData);
            ObjectMapper objectMapper = new ObjectMapper();

            String strTestInfo = testData.replace("\"","＂");
            strTestInfo = strTestInfo.substring(1, strTestInfo.length()-1);
            String[] strTestInfoArr = strTestInfo.split(", ");
            String strTestInfo2 = "";
            String strTestInfoTemp = "";
            String strTestInfoTemp2 = "";
            for (int i = 0; i < strTestInfoArr.length; i++) {
                if (strTestInfoArr[i].split("=").length > 1) {
                    strTestInfoTemp2 = strTestInfoArr[i].split("=")[1];
                    strTestInfoTemp = strTestInfoArr[i].split("=")[0] + "\":\"" + strTestInfoTemp2;
                    strTestInfo2 += "\"" + strTestInfoTemp + "\",";
                } else {
                    if(strTestInfo2.length() > 2) {
                        strTestInfo2 = strTestInfo2.substring(0, strTestInfo2.length() - 2);
                        strTestInfo2 += ", " + strTestInfoArr[i] + "\",";
                    }
                }
            }
            //System.out.println("strTestInfo2 111 ==================================" +strTestInfo2);
            if(strTestInfo2.length() > 1) {
                strTestInfo2 = "{" + strTestInfo2.substring(0, strTestInfo2.length() - 1) + "}";
            }
            Map<String, Object> testInfoMap2 = objectMapper.readValue(strTestInfo2, Map.class);
//            for (String key : testInfoMap2.keySet()) {
//                System.out.println("dataMap ==================================" + key + " : " + testInfoMap2.get(key));
//            }
            return testInfoMap2;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<String, Object> dtoToMapTestData(String testData) throws Exception {
        try {
            //System.out.println("dtoToMapTestData ==================================" + testData);
            ObjectMapper objectMapper = new ObjectMapper();

            String[] testDtoArr = testData.split("\\(");
            String strTestDto = testData.replace("\"","＂");
            strTestDto = strTestDto.replace(testDtoArr[0] + "(", "");
            strTestDto = strTestDto.substring(0, strTestDto.length() - 1);
            String[] strTestDtoArr2 = strTestDto.split(", ");
            String strTestDto2 = "";
            String strTestDtoTemp = "";
            String strTestDtoTemp2 = "";
            for (int i = 0; i < strTestDtoArr2.length; i++) {
                if (strTestDtoArr2[i].split("=").length > 1) {
                    strTestDtoTemp2 = strTestDtoArr2[i].split("=")[1];
                    strTestDtoTemp = strTestDtoArr2[i].split("=")[0] + "\":\"" + strTestDtoTemp2;
                    strTestDto2 += "\"" + strTestDtoTemp + "\",";
                } else {
                    if(strTestDto2.length() > 2) {
                        strTestDto2 = strTestDto2.substring(0, strTestDto2.length() - 2);
                        strTestDto2 += ", " + strTestDtoArr2[i] + "\",";
                    }
                }
            }
            if(strTestDto2.length() > 1) {
                strTestDto2 = "{" + strTestDto2.substring(0, strTestDto2.length() - 1) + "}";
            }

            Map<String, Object> testDtoMap2 = objectMapper.readValue(strTestDto2, Map.class);
            for (String key : testDtoMap2.keySet()) {
                if("result".equals(key)) {
                    if (testDtoMap2.get("code").equals("S051")) {
                        if ("Not Detected, summary=".equals(testDtoMap2.get(key))) {
                            testDtoMap2.put(key, "Not Detected");
                        }
                    }
                }
                //System.out.println("dto dataMap ==================================" + key + " : " + testDtoMap2.get(key));
            }

            //System.out.println("dtoToMapTestData ======: " + testDtoMap2);
            return testDtoMap2;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static final class Variant {
        private String gene;
        private String dnaChange;
        private String predictedAa;
        private String zygosity;
        private String omim;
        private String inherit;
        private String clazz;
    }

    private static final class ReportDataSet {
        private Map<String, Map<String, Object>> mapParams;
        private Map<String, Object> reportMap;
        private Map<String, Object> addendumMap;
        private JSONArray variantArr;
        private JSONArray variantArr2;
        private JSONArray variantArr3;
        private Map<String, Object> mlpaResultMap;
        private JSONArray resultList;
        private Map<String, Object> qcMap;
        private Map<String, Object> hyperMap;
        private Map<String, Object> geneMap;
        private JSONArray geneList;
        private JSONArray geneList2;
        private JSONArray geneList3;
        private JSONArray riskList;
        private JSONArray riskList2;
        private JSONArray indentList;
        private JSONArray indentList2;
        private JSONArray indentList3;
        private JSONArray indentList4;
        private JSONArray indentList5;
        private JSONArray indentList6;
        private JSONArray indentList7;
        private JSONArray indentList8;
        private JSONArray indentList9;
        private JSONArray indentList10;
        private JSONArray geneEssentList;
        private JSONArray geneAddList;
        private JSONArray tableList;
        private JSONArray chartList;
        private JSONArray chartList1;
        private JSONArray chartList2;
        private JSONArray chartList3;
        private JSONArray chartList4;
        private Map<String, Object> tpMap;
        private JSONArray Tier1;
        private JSONArray Tier2;
        private JSONArray Tier3;
        private JSONArray riskTier2;
        private JSONArray riskTier3;
    }
}