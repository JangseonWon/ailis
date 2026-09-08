package com.idrsys.web.utils;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

public class SearchParamParserTest {
    @Test
    public void simpleParseTest() throws InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        SearchTestDto result = SearchParamParser.parseToSearchDto("ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D", SearchTestDto.class);

        assertThat(result, is(notNullValue()));
        assertThat(result.ordStatusCd, is(504002L));
        assertThat(result.searchType, is("ordNo"));
        assertThat(result.searchVal, is(""));
    }

    @Test
    public void parameeterizedParseTest() throws InstantiationException, IllegalAccessException, ParseException, InvocationTargetException, NoSuchMethodException {
        SearchTestDto result = SearchParamParser.parseToSearchDto("ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D,payTpCd%3D503010,payTpCd%3D503020,testDate%3D2020-07-21,testLocalDate%3D2020-07-21,testLocalTime%3D13:06:00,testLocalDateTime%3D2020-07-21%2013:06:00", SearchTestDto.class);

        assertThat(result, is(notNullValue()));
        assertThat(result.ordStatusCd, is(504002L));
        assertThat(result.searchType, is("ordNo"));
        assertThat(result.searchVal, is(""));
        assertThat(result.payTpCd.size(), is(2));
        assertThat(result.payTpCd.get(0), is(503010L));
        assertThat(result.payTpCd.get(1), is(503020L));

        Date date = new SimpleDateFormat("yyyy-MM-dd").parse("2020-07-21");
        assertThat(result.testDate, is(date));

        DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate expectLocalDate = LocalDate.parse("2020-07-21", DATE_FORMATTER);
        assertThat(result.testLocalDate, is(expectLocalDate));

        DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime expectLocalTime = LocalTime.parse("13:06:00", TIME_FORMATTER);
        assertThat(result.testLocalTime, is(expectLocalTime));

        DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime expectLocalDateTime = LocalDateTime.parse("2020-07-21 13:06:00", DATETIME_FORMATTER);
        assertThat(result.testLocalDateTime, is(expectLocalDateTime));
    }

    @Test
    public void parameeterizedParseArrayTest() throws InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        SearchArrayTestDto result = SearchParamParser.parseToSearchDto("ordStatusGroup%3D,ordStatusCd%3D504002,searchType%3DordNo,searchVal%3D,payTpCd%3D503010,payTpCd%3D503020", SearchArrayTestDto.class);

        assertThat(result, is(notNullValue()));
        assertThat(result.ordStatusCd, is(504002L));
        assertThat(result.searchType, is("ordNo"));
        assertThat(result.searchVal, is(""));
        assertThat(result.searchVal, is(notNullValue()));
        assertThat(result.nullField, is(nullValue()));
        assertThat(result.payTpCd.length, is(2));
        assertThat(result.payTpCd[0], is(503010L));
        assertThat(result.payTpCd[1], is(503020L));
    }

    @Test
    public void memberListParamTest() throws InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        CustomerSearchDto result = SearchParamParser.parseToSearchDto("searchType%253D%2CsearchVal%253D%2CcustTp%253D%2CregDtMin%253D%2CregDtMax%253D", CustomerSearchDto.class);
        System.out.println(result);
    }

    static class SearchTestDto {
        private Long ordStatusCd;
        private String searchType;
        private String searchVal;
        private List<Long> payTpCd;
        private Date testDate;
        private LocalDate testLocalDate;
        private LocalTime testLocalTime;
        private LocalDateTime testLocalDateTime;

        public SearchTestDto() {
        }

        public Long getOrdStatusCd() {
            return ordStatusCd;
        }

        public void setOrdStatusCd(Long ordStatusCd) {
            this.ordStatusCd = ordStatusCd;
        }

        public String getSearchType() {
            return searchType;
        }

        public void setSearchType(String searchType) {
            this.searchType = searchType;
        }

        public String getSearchVal() {
            return searchVal;
        }

        public void setSearchVal(String searchVal) {
            this.searchVal = searchVal;
        }

        public List<Long> getPayTpCd() {
            return payTpCd;
        }

        public void setPayTpCd(List<Long> payTpCd) {
            this.payTpCd = payTpCd;
        }

        public Date getTestDate() {
            return testDate;
        }

        public void setTestDate(Date testDate) {
            this.testDate = testDate;
        }

        public LocalDate getTestLocalDate() {
            return testLocalDate;
        }

        public void setTestLocalDate(LocalDate testLocalDate) {
            this.testLocalDate = testLocalDate;
        }

        public LocalTime getTestLocalTime() {
            return testLocalTime;
        }

        public void setTestLocalTime(LocalTime testLocalTime) {
            this.testLocalTime = testLocalTime;
        }

        public LocalDateTime getTestLocalDateTime() {
            return testLocalDateTime;
        }

        public void setTestLocalDateTime(LocalDateTime testLocalDateTime) {
            this.testLocalDateTime = testLocalDateTime;
        }
    }

    static class SearchArrayTestDto {
        private Long ordStatusCd;
        private String searchType;
        private String searchVal;
        private String nullField;
        private Long[] payTpCd;

        public SearchArrayTestDto() {
        }

        public Long getOrdStatusCd() {
            return ordStatusCd;
        }

        public void setOrdStatusCd(Long ordStatusCd) {
            this.ordStatusCd = ordStatusCd;
        }

        public String getSearchType() {
            return searchType;
        }

        public void setSearchType(String searchType) {
            this.searchType = searchType;
        }

        public String getSearchVal() {
            return searchVal;
        }

        public void setSearchVal(String searchVal) {
            this.searchVal = searchVal;
        }

        public String getNullField() {
            return nullField;
        }

        public void setNullField(String nullField) {
            this.nullField = nullField;
        }

        public Long[] getPayTpCd() {
            return payTpCd;
        }

        public void setPayTpCd(Long[] payTpCd) {
            this.payTpCd = payTpCd;
        }
    }

    static class CustomerSearchDto {
        private Long custTp;
        private Long regChnl;
        private LocalDate regDtMin;
        private LocalDate regDtMax;
        private String addr1;
        private String searchType;
        private String searchVal;

        public CustomerSearchDto() {
        }

        public Long getCustTp() {
            return custTp;
        }

        public void setCustTp(Long custTp) {
            this.custTp = custTp;
        }

        public Long getRegChnl() {
            return regChnl;
        }

        public void setRegChnl(Long regChnl) {
            this.regChnl = regChnl;
        }

        public LocalDate getRegDtMin() {
            return regDtMin;
        }

        public void setRegDtMin(LocalDate regDtMin) {
            this.regDtMin = regDtMin;
        }

        public LocalDate getRegDtMax() {
            return regDtMax;
        }

        public void setRegDtMax(LocalDate regDtMax) {
            this.regDtMax = regDtMax;
        }

        public String getAddr1() {
            return addr1;
        }

        public void setAddr1(String addr1) {
            this.addr1 = addr1;
        }

        public String getSearchType() {
            return searchType;
        }

        public void setSearchType(String searchType) {
            this.searchType = searchType;
        }

        public String getSearchVal() {
            return searchVal;
        }

        public void setSearchVal(String searchVal) {
            this.searchVal = searchVal;
        }

        @Override
        public String toString() {
            return "CustomerSearchDto{" +
                    "custTp=" + custTp +
                    ", regChnl=" + regChnl +
                    ", regDtMin=" + regDtMin +
                    ", regDtMax=" + regDtMax +
                    ", addr1='" + addr1 + '\'' +
                    ", searchType='" + searchType + '\'' +
                    ", searchVal='" + searchVal + '\'' +
                    '}';
        }
    }
}
