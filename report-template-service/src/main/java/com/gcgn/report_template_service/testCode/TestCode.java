package com.gcgn.report_template_service.testCode;

import java.util.HashMap;
import java.util.Map;

public class TestCode {
    private static final String[][] ballondorCode = {{"T033", "T034"},{"other","center","#484848","#efefef","#efefef","","Open Sans"}};
    private static final String[][] wesCode = {{"T001", "T016", "T023",
            "N134", "N135", "N136",
            "N208", "N209", "N210", "N211",
            "ON134", "ON135", "ON136",
            "ON201", "ON209", "ON210", "ON211",
            "R2300101"},{"wes","center","#484848","#efefef","#efefef","","Open Sans"}};
    private static final String[][] dgsCode = {{
            "N127",
            "N137", "N138", "N139",
            "ON127",
            "ON137", "ON138", "ON139"},{"dgs","center","#484848","#efefef","#efefef","",""}};
    private static final String[][] singleCode = {{
            "N027",
            "N057", "N059",
            "S030", "S032", "S034",
            "S053", "S054", "S055",
            "S064", "S065", "S067",
            "S104",
            "S123",
            "S125", "S126", "S127", "S128", "S129",
            "N257"
    }, {"single","left","#333f48","#efefef","#efefef","/img/header/Gene.png",""}};
    private static final String[][] singleCode1 = {{
            "X009",
            "Z137", "Z138",
            "G068", "G069" //BRCA
    }, {"single/brca","left","#e24585","#efefef","#efefef","/img/header/Cancer.png",""}};
    private static final String[][] singleCode2= {{
            "S061", "S062", "S063",
            "Z141", "Z962", "Z964" //CANCER
    }, {"single/cancer","left","#e24585","#efefef","#efefef","/img/header/Cancer.png",""}};
    private static final String[][] sangerCode= {{
            "N147", "S022", "S121", "ON147", "OT036", "OS022"
    }, {"single/sanger","left","#333f48","#efefef","#efefef","/img/header/Gene.png",""}};
    private static final String[][] withSingleCode= {{
            "N058"
    }, {"single/withSingle","left","#333f48","#efefef","#efefef","/img/header/Gene.png",""}};

    private static final String[][] panelCode = {{
            "N037", "N038", "N039",
            "N041", "N042", "N043", "N044", "N045", "N046", "N047", "N048", "N049",
            "N050", "N051", "N052", "N053", "N054", "N055",
            "N062", "N067",
            "N071", "N072", "N073", "N078", "N079",
            "N080", "N081", "N084",
            "N095", "N096", "N097", "N098", "N099",
            "N100", "N106", "N107", "N108",
            "N110",
            "N122", "N123",
            "N130",
            "N148", "N149",
            "N176",
            "N180", "N181", "N182", "N183", "N184",
            "N187", "N188", "N189", "N190", "N191", "N192", "N193", "N194",
            "N214", "N215", "N216", "N217", "N218", "N219", "N220", "N221", "N222", "N223", "N224", "N225", "N226", "N227", "N228", "N229",
            "N230", "N231", "N232", "N233", "N234", "N235", "N236", "N237", "N238", "N239", "N240", "N241", "N242", "N243", "N244", "N245", "N246",
            "N247", "N248", "N249", "N250",
            "H001", "H002", "H003", "H004", "H005", "H006", "H007", "H008", "H009", "H010", "H011",
            "ON122"                                                 //panel 영문
    }, {"panel","left","#548235","#efefef","#efefef","/img/header/RareDisease.png",""}};

    private static final String[][] panelCode2 = {{
            "G2200101", "G2200201", "N040", "N076", "N119", "I001"  //분홍색 헤더
    }, {"panel","left","#e24585","#efefef","#efefef","/img/header/Cancer.png",""}};

    private static final String[][] panelCode3 = {{
            "ON001", "ON040"                                         //표지패턴
    }, {"panel/ENUS","left","#e1615c","#0d3663","#efefef","/img/header/Cancer.png",""}};

    private static final String[][] hrdCode = {{"N140", "ON140"},{"hrd","left","#3d97a5","#00aeb3","#efefef","/img/header/HRD.png",""}};
    private static final String[][] mrdCode = {{
            "N150", "N151", "N152"
    }, {"mrd","left","#8e3a80","#e1b6da","#efefef","/img/header/혈액암.png",""}};

    private static final String[][] mrdScreenCode = {{
            "N144", "N145", "N146"
    }, {"mrd","left","#8e3a80","#e1b6da","#efefef","/img/header/혈액암.png",""}};

    private static final String[][] N159Code = {{
            "N159"
    }, {"mrd","left","#8e3a80","#efefef","#efefef","",""}};
    private static final String[][] geneplusCode = {{
            "S077", "S078",
            "S080", "S081", "S082", "S083", "S084", "S085", "S086", "S087", "S088", "S089",
            "S090", "S091", "S092", "S093",
            "S102", "S103", "S109", "S110",
            "S113", "S119", "S120",
            "N121"
    }, {"geneplus","left","#333f48","#efefef","#efefef","/img/header/Gene.png",""}};
    private static final String[][] geneplusCode1 = {{
            "S096", "S097"
    }, {"geneplus/brca","left","#e24585","#efefef","#efefef","/img/header/Cancer.png",""}};

    private static final String[][] solidTumor2Code = {{
            "N198", "N199", "N200",
            "ON198", "ON199", "ON200",
            "G0022402"
    }, {"solidTumor2","left","#2f5597","#efefef","#efefef","/img/header/고형암.png","Calibri"}};

    private static final String[][] bloodCancerCode = {{
            "N064", "N065",
            "N082", "N083",
            "N093", "N094",
            "N104", "N105",
            "N157",
            "ON064", "ON065",
            "ON082", "ON083",
            "ON104"
    }, {"bloodCancer","left","#8e3a80","#efefef","#efefef","/img/header/혈액암.png",""}};
    private static final String[][] S051Code = {{"S051"},{"etc","center","#efefef","#efefef","#efefef","/img/header/etc.png","Open Sans"}};

    private static final String[][] gnScrnCode1 = {{"N087", "J020", "ON087"},{"genomeScreen/gs1","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn1/",""}};
    private static final String[][] gnScrnCode2 = {{"N088", "J021", "ON088"},{"genomeScreen/gs2","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn2/",""}};
    private static final String[][] gnScrnCode3 = {{"N089", "J019", "N112", "N075"},{"genomeScreen/gs3","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn3/",""}};
    private static final String[][] gnScrnCode4 = {{"ON089"},{"genomeScreen/gs4","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn3/",""}};
    private static final String[][] gnScrnCode5 = {{"N185"},{"genomeScreen/gs5","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn3/",""}};
    private static final String[][] gnScrnCode6 = {{"N090", "J018"},{"genomeScreen/gs6","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn6/",""}};
    private static final String[][] gnScrnCode7 = {{"N074"},{"genomeScreen/gs7","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn6/",""}};
    private static final String[][] gnScrnCode8 = {{"ON090"},{"genomeScreen/gs8","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn6/",""}};
    private static final String[][] gnScrnCode9 = {{"N101", "N111"},{"genomeScreen/gs9","center","#efefef","#d1d1d1","#B5B5B5","/img/header/gnscrn9/",""}};

    private Map<String,String[][]> codeSet() {
        Map<String,String[][]> codeMap = new HashMap<>();
        codeMap.put("code1",ballondorCode);
        codeMap.put("code2",wesCode);
        codeMap.put("code3",dgsCode);
        codeMap.put("code4",singleCode);
        codeMap.put("code5",singleCode1);
        codeMap.put("code6",singleCode2);
        codeMap.put("code7",sangerCode);
        codeMap.put("code8",withSingleCode);
        codeMap.put("code9",panelCode);
        codeMap.put("code10",panelCode2);
        codeMap.put("code11",hrdCode);
        codeMap.put("code12",mrdCode);
        codeMap.put("code13",mrdScreenCode);
        codeMap.put("code14",N159Code);
        codeMap.put("code15",geneplusCode);
        codeMap.put("code16",geneplusCode1);
        codeMap.put("code17",solidTumor2Code);
        codeMap.put("code18",bloodCancerCode);
        codeMap.put("code19",S051Code);
        codeMap.put("code20",gnScrnCode1);
        codeMap.put("code21",gnScrnCode2);
        codeMap.put("code22",gnScrnCode3);
        codeMap.put("code23",gnScrnCode4);
        codeMap.put("code24",gnScrnCode5);
        codeMap.put("code25",gnScrnCode6);
        codeMap.put("code26",gnScrnCode7);
        codeMap.put("code27",gnScrnCode8);
        codeMap.put("code28",gnScrnCode9);
        codeMap.put("code29",panelCode3);
        return codeMap;
    }

    public String projectName(String code) {
        String reProjectName = "";
        Map<String,String[][]> codeMap = codeSet();

        for(int i=0;i < codeMap.size();i++) {
            for(int j=0;j < codeMap.get("code" + (i + 1))[0].length;j++) {
                if (codeMap.get("code" + (i + 1))[0][j].equals(code)) {
                    reProjectName = codeMap.get("code" + (i + 1))[1][0];
                }
            }
        }

        return  reProjectName;
    }

    public String[] projectSet(String code) {
        String[] reProjectSet = null;
        Map<String,String[][]> codeMap = codeSet();
        for(int i=0;i < codeMap.size();i++) {
            for(int j=0;j < codeMap.get("code" + (i + 1))[0].length;j++) {
                if (codeMap.get("code" + (i + 1))[0][j].equals(code)) {
                    reProjectSet = codeMap.get("code" + (i + 1))[1];
                }
            }
        }

        return  reProjectSet;
    }
}
