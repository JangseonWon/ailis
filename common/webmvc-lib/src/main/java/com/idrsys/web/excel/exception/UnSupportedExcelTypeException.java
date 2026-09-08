package com.idrsys.web.excel.exception;

import com.idrsys.web.excel.ExcelException;

public class UnSupportedExcelTypeException extends ExcelException {

	public UnSupportedExcelTypeException(String message) {
		super(message, null);
	}

}
