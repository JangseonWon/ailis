package com.idrsys.web.excel.excel;

import com.idrsys.web.excel.exception.ExcelInternalException;
import com.idrsys.web.excel.resource.*;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static com.idrsys.web.excel.utils.SuperClassReflectionUtils.getField;

public abstract class XSSFExcelFile<T> implements ExcelFile<T> {

    protected XSSFWorkbook wb;
    protected Sheet sheet;
    protected ExcelRenderResource resource;

    /**
     *XSSFExcelFile
     * @param type Class type to be rendered
     */
    public XSSFExcelFile(Class<T> type) {
        this(Collections.emptyList(), type, new DefaultDataFormatDecider());
    }

    /**
     * XSSFExcelFile
     * @param data List Data to render excel file. data should have at least one @ExcelColumn on fields
     * @param type Class type to be rendered
     */
    public XSSFExcelFile(List<T> data, Class<T> type) {
        this(data, type, new DefaultDataFormatDecider());
    }

    /**
     * XSSFExcelFile
     * @param data List Data to render excel file. data should have at least one @ExcelColumn on fields
     * @param type Class type to be rendered
     * @param dataFormatDecider Custom DataFormatDecider
     */
    public XSSFExcelFile(List<T> data, Class<T> type, DataFormatDecider dataFormatDecider) {
        validateData(data);
        this.wb = new XSSFWorkbook();
        this.resource = ExcelRenderResourceFactory.prepareRenderResource(type, wb, dataFormatDecider);
        renderExcel(data);
    }

    protected void validateData(List<T> data) { }

    protected abstract void renderExcel(List<T> data);

    protected void renderHeadersWithNewSheet(Sheet sheet, int rowIndex, int columnStartIndex) {
        Row row = sheet.createRow(rowIndex);
        int columnIndex = columnStartIndex;
        for (String dataFieldName : resource.getDataFieldNames()) {
            Cell cell = row.createCell(columnIndex++);
            cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.HEADER));
            cell.setCellValue(resource.getExcelHeaderName(dataFieldName));
        }
    }

    protected void renderBody(Object data, int rowIndex, int columnStartIndex) {
        Row row = sheet.createRow(rowIndex);
        int columnIndex = columnStartIndex;
        for (String dataFieldName : resource.getDataFieldNames()) {
            Cell cell = row.createCell(columnIndex++);
            try {
                Field field = getField(data.getClass(), (dataFieldName));
                field.setAccessible(true);
                cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.BODY));
                Object cellValue = field.get(data);
                renderCellValue(cell, cellValue);
            } catch (Exception e) {
                throw new ExcelInternalException(e.getMessage(), e);
            }
        }
    }

    private void renderCellValue(Cell cell, Object cellValue) {
        if (cellValue instanceof Number) {
            Number numberValue = (Number) cellValue;
            cell.setCellValue(numberValue.doubleValue());
            return;
        }
        if(cellValue instanceof Enum<?>){

        }
        cell.setCellValue(cellValue == null ? "" : cellValue.toString());
    }

    public ResponseEntity<byte[]> write(String fileName) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        byte[] bytes = out.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment",fileName+".xlsx");
        wb.close();
        out.close();
        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }


}
