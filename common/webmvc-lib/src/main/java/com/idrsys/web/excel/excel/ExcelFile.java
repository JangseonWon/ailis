package com.idrsys.web.excel.excel;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public interface ExcelFile<T> {

	ResponseEntity<byte[]> write(String fileName) throws IOException;

	void addRows(List<T> data);

}
