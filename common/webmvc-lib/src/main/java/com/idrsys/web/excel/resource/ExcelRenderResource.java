package com.idrsys.web.excel.resource;


import org.apache.poi.ss.usermodel.CellStyle;

import com.idrsys.web.excel.resource.collection.PreCalculatedCellStyleMap;

import java.util.List;
import java.util.Map;

public class ExcelRenderResource {

	private PreCalculatedCellStyleMap styleMap;

	// TODO dataFieldName -> excelHeaderName Map Abstraction
	private final Map<String, String> excelHeaderNames;
    private List<String> dataFieldNames;

	public ExcelRenderResource(PreCalculatedCellStyleMap styleMap,
							   Map<String, String> excelHeaderNames, List<String> dataFieldNames) {
		this.styleMap = styleMap;
		this.excelHeaderNames = excelHeaderNames;
		this.dataFieldNames = dataFieldNames;
	}

	public List<String> getDataFieldNames() {
		return dataFieldNames;
	}

	public CellStyle getCellStyle(String dataFieldName, ExcelRenderLocation excelRenderLocation) {
		return styleMap.get(ExcelCellKey.of(dataFieldName, excelRenderLocation));
	}

	public String getExcelHeaderName(String dataFieldName) {
		return excelHeaderNames.get(dataFieldName);
	}

}
