package com.greencross.lims.reportExport;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Map;

public class ReportExportPDF<T> {
    public void reportCallTest(String reportData) throws Exception {
        String url = "http://localhost:8899/api/reportTemplate"; // 호출할 외부 API 를 입력한다.
        reportCall(reportData, url);
    }

    public void reportCallTest(String reportData, String reportUrl) throws Exception {
        String url = "http://localhost:8899/api/reportTemplate"+reportUrl; // 호출할 외부 API 를 입력한다.
        reportCall(reportData, url);
    }

    private void reportCall(String reportData, String reportUrl) throws Exception {
        URL url = new URL(reportUrl); // 호출할 외부 API 를 입력한다.
        HttpURLConnection conn = (HttpURLConnection) url.openConnection(); // header에 데이터 통신 방법을 지정한다.
        try {
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");

            // Post인 경우 데이터를 OutputStream으로 넘겨 주겠다는 설정
            conn.setDoOutput(true);

            // Request body message에 전송
            OutputStreamWriter os = new OutputStreamWriter(conn.getOutputStream());
            os.write(reportData);
            os.flush();

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String sUbRtn;
            String sRtn = "";
            while(true)
            {
                sUbRtn = in.readLine();
                if( sUbRtn == null) break;
                sRtn = URLDecoder.decode(sUbRtn, "UTF-8");
            }
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> returnMap = objectMapper.readValue(sRtn, Map.class);
            System.out.println("================================="+returnMap.get("rtnResult"));
            in.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            conn.disconnect();
        }
    }
}
