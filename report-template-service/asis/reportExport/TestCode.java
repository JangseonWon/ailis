package com.greencross.lims.reportExport;

import java.util.HashMap;
import java.util.Map;

public class TestCode {
    private static final String[][] ballondorCode = {{"T033", "T034"},{""}};
    private static final String[][] wesCode = {{"T001", "T016", "T023",
            "N134", "N135", "N136",
            "N208", "N209", "N210", "N211",
            "ON134", "ON135", "ON136",
            "ON201", "ON209", "ON210", "ON211",
            "R2300101"},{"WES"}};
    private static final String[][] dgsCode = {{
            "N127",
            "N137", "N138", "N139",
            "ON127",
            "ON137", "ON138", "ON139"},{"DGS"}};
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
            }, {"SINGLE"}};
    private static final String[][] singleCode1 = {{
            "X009",
            "Z137", "Z138",
            "G068", "G069" //BRCA
    }, {"SINGLE"}};
    private static final String[][] singleCode2= {{
            "S061", "S062", "S063",
            "Z141", "Z962", "Z964" //CANCER
    }, {"SINGLE"}};
    private static final String[][] sangerCode= {{
            "N147", "S022", "S121", "ON147", "OT036", "OS022"
    }, {"SANGER"}};
    private static final String[][] withSingleCode= {{
            "N058"
    }, {"WESSINGLE"}};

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
            "ON122",                                                 //panel 영문
            "ON001", "ON040"                                         //표지패턴은 미작업
    }, {"PANEL"}};

    private static final String[][] panelCode2 = {{
            "G2200101", "G2200201", "N040", "N076", "N119", "I001"  //분홍색 헤더
    }, {"PANEL"}};

    private static final String[][] hrdCode = {{"N140", "ON140"},{"hrd"}};

    private static final String[][] mrdCode = {{
            "N150", "N151", "N152"
    }, {"MRD"}};

    private static final String[][] mrdCode1 = {{
            "N144", "N145", "N146"
    }, {"MRDSCREEN"}};

    private static final String[][] mrdCode2 = {{
            "N159"
    }, {"MRDN159"}};

    private static final String[][] geneplusCode = {{
			"S077", "S078",
			"S080", "S081", "S082", "S083", "S084", "S085", "S086", "S087", "S088", "S089",
			"S090", "S091", "S092", "S093",
			"S102", "S103", "S109", "S110",
			"S113", "S119", "S120",
			"N121"
    }, {"GENEPLUS"}};
    private static final String[][] geneplusCode1 = {{
            "S096", "S097"
    }, {"GENEPLUS"}};

    private static final String[][] solidTumor2Code = {{
            "N198", "N199", "N200",
            "ON198", "ON199", "ON200",
            "G0022402"
    }, {"SOLIDTUMOR2"}};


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
        codeMap.put("code13",geneplusCode);
        codeMap.put("code14",geneplusCode1);
        codeMap.put("code15",solidTumor2Code);
        return codeMap;
    }

    public String testGubun(String code) {
        String testGubun = "";
        Map<String,String[][]> codeMap = codeSet();

        for(int i=0;i < codeMap.size();i++) {
            for(int j=0;j < codeMap.get("code" + (i + 1))[0].length;j++) {
                if (codeMap.get("code" + (i + 1))[0][j].equals(code)) {
                    testGubun = codeMap.get("code" + (i + 1))[1][0];
                }
            }
        }

        return  testGubun;
    }
}
