package com.idrsys.web.excel.excel;

import com.idrsys.web.excel.exception.ExcelInternalException;
import com.idrsys.web.excel.resource.*;
import com.idrsys.web.excel.utils.DataFormatterUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static com.idrsys.web.excel.utils.SuperClassReflectionUtils.getField;

public abstract class SXSSFExcelFile<T> implements ExcelFile<T> {

	protected static final SpreadsheetVersion supplyExcelVersion = SpreadsheetVersion.EXCEL2007;

	protected SXSSFWorkbook wb;
	protected Sheet sheet;
	protected ExcelRenderResource resource;

	/**
	 *SXSSFExcelFile
	 * @param type Class type to be rendered
	 */
	public SXSSFExcelFile(Class<T> type) {
		this(Collections.emptyList(), type, new DefaultDataFormatDecider());
	}

	/**
	 * SXSSFExcelFile
	 * @param data List Data to render excel file. data should have at least one @ExcelColumn on fields
	 * @param type Class type to be rendered
	 */
	public SXSSFExcelFile(List<T> data, Class<T> type) {
		this(data, type, new DefaultDataFormatDecider());
	}

	/**
	 * SXSSFExcelFile
	 * @param data List Data to render excel file. data should have at least one @ExcelColumn on fields
	 * @param type Class type to be rendered
	 * @param dataFormatDecider Custom DataFormatDecider
	 */
	public SXSSFExcelFile(List<T> data, Class<T> type, DataFormatDecider dataFormatDecider) {
		validateData(data);
		this.wb = new SXSSFWorkbook();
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

	protected void renderHeadersWithNewSheetRowColumnSwitch(Sheet sheet, int columnIndex, int rowStartIndex) {
		int rowIndex = rowStartIndex;
		for (String dataFieldName : resource.getDataFieldNames()) {
			Row row = sheet.getRow(rowIndex);
			if (row == null) {
				row = sheet.createRow(rowIndex);
			}
			Cell cell = row.createCell(columnIndex);
			cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.HEADER));
			cell.setCellValue(resource.getExcelHeaderName(dataFieldName));
			rowIndex++;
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
				renderCellValue(cell, cellValue, dataFieldName);
			} catch (Exception e) {
				throw new ExcelInternalException(e.getMessage(), e);
			}
		}
	}

	protected void renderBodyRowColumnSwitch(Object data, int columnIndex, int rowStartIndex) {
		int rowIndex = rowStartIndex;
		for (String dataFieldName : resource.getDataFieldNames()) {
			Row row = sheet.getRow(rowIndex);
			if (row == null) {
				row = sheet.createRow(rowIndex);
			}
			Cell cell = row.createCell(columnIndex);
			try {
				Field field = getField(data.getClass(), dataFieldName);
				field.setAccessible(true);
				cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.BODY));
				Object cellValue = field.get(data);
				renderCellValue(cell, cellValue, dataFieldName);
			} catch (Exception e) {
				throw new ExcelInternalException(e.getMessage(), e);
			}
			rowIndex++;
		}
	}

	private void renderCellValue(Cell cell, Object cellValue, String dataFieldName) {
		// 데이터 포맷팅
		String formattedValue = DataFormatterUtil.format(dataFieldName, cellValue != null ? cellValue.toString() : "");

		if (cellValue instanceof Number) {
			Number numberValue = (Number) cellValue;
			cell.setCellValue(numberValue.doubleValue());
			return;
		} else if (cellValue instanceof String) {
			String stringValue = (String) cellValue;
			if(formattedValue != null){
				DataFormatterUtil.format(dataFieldName, stringValue);
			}
		} else if (cellValue instanceof Date) {
			Date dateValue = (Date) cellValue;
			cell.setCellValue(dateValue);
		} else if(cellValue instanceof Boolean) {

		}
		cell.setCellValue(formattedValue == null ? "" : formattedValue);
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
