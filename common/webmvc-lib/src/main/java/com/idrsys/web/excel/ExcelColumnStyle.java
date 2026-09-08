package com.idrsys.web.excel;


import com.idrsys.web.excel.style.ExcelCellStyle;

public @interface ExcelColumnStyle {

	/**
	 * Specifies the class that implements {@link ExcelCellStyle}.
	 * This can be an enum or any class that implements the interface.
	 * If an enum is not used, the {@code enumName} will be ignored.
	 *
	 * @return the class implementing ExcelCellStyle
	 * @see com.idrsys.web.excel.style.DefaultExcelCellStyle
	 * @see com.idrsys.web.excel.style.CustomExcelCellStyle
	 */
	Class<? extends ExcelCellStyle> excelCellStyleClass();

	/**
	 * name of Enum implements {@link ExcelCellStyle}
	 * if not use Enum, enumName will be ignored
	 */
	String enumName() default "";

}
