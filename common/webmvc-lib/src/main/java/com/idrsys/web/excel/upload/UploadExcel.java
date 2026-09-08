package com.idrsys.web.excel.upload;

import com.idrsys.web.excel.ExcelColumn;
import com.idrsys.web.excel.exception.NoExcelColumnAnnotationsException;
import com.idrsys.web.excel.upload.celltype.CellValueSetter;
import com.idrsys.web.excel.upload.celltype.LocalDateTimeCellValueSetter;
import com.idrsys.web.exception.UserDefinedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class UploadExcel {
    private static final Map<Class<?>, CellValueSetter> CELL_VALUE_SETTERS = new HashMap<>();
    private static final Logger log = LogManager.getLogger(UploadExcel.class);

    static {
        CELL_VALUE_SETTERS.put(String.class, (field, instance, cell) -> {
            field.set(instance, cell.getStringCellValue());
        });
        CELL_VALUE_SETTERS.put(int.class, (field, instance, cell) -> {
            field.set(instance, (int) cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(Integer.class, (field, instance, cell) -> {
            field.set(instance, (int) cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(boolean.class, (field, instance, cell) -> {
            field.set(instance, cell.getBooleanCellValue());
        });
        CELL_VALUE_SETTERS.put(Boolean.class, (field, instance, cell) -> {
            field.set(instance, cell.getBooleanCellValue());
        });
        CELL_VALUE_SETTERS.put(long.class, (field, instance, cell) -> {
            field.set(instance, (long) cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(Long.class, (field, instance, cell) -> {
            field.set(instance, (long) cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(double.class, (field, instance, cell) -> {
            field.set(instance, cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(Double.class, (field, instance, cell) -> {
            field.set(instance, cell.getNumericCellValue());
        });
        CELL_VALUE_SETTERS.put(BigDecimal.class, (field, instance, cell) -> {
            field.set(instance, BigDecimal.valueOf(cell.getNumericCellValue()));
        });
        CELL_VALUE_SETTERS.put(LocalDateTime.class, new LocalDateTimeCellValueSetter());
        // ... 다른 타입에 대한 처리 추가
    }

    public static <T> List<T> readExcel(MultipartFile file, Class<T> type, int startRow) throws IOException, ReflectiveOperationException {
        List<T> result = new ArrayList<>();
        InputStream inputStream = file.getInputStream();
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        Map<String, Integer> headerMap = getHeaderMap(sheet.getRow(0), type);

        try {
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                T instance = type.getDeclaredConstructor().newInstance();
                for (Field field : type.getDeclaredFields()) {
                    if (field.isAnnotationPresent(ExcelColumn.class)) {
                        ExcelColumn excelColumn = field.getAnnotation(ExcelColumn.class);
                        String headerName = excelColumn.value();
                        Integer columnIndex = headerMap.get(headerName);
                        if (columnIndex != null) {
                            Cell cell = row.getCell(columnIndex);
                            field.setAccessible(true);
                            setFieldValue(field, instance, cell);
                        }
                    }
                }
                result.add(instance);
            }
        }catch (Exception e){
            throw new ReflectiveOperationException("엑셀 데이터 처리 중 오류 발생: " + e.getMessage());

        }

        workbook.close();
        inputStream.close();
        return result;
    }

    private static <T> Map<String, Integer> getHeaderMap(Row headerRow, Class<T> type) throws NoExcelColumnAnnotationsException {
        Map<String, Integer> headerMap = new HashMap<>();

        for (Cell cell : headerRow) {
            String headerName = cell.getStringCellValue();
            for (Field field : type.getDeclaredFields()) {
                if (field.isAnnotationPresent(ExcelColumn.class)) {
                    ExcelColumn excelColumn = field.getAnnotation(ExcelColumn.class);
                    if (excelColumn.value().equals(headerName)) {
                        headerMap.put(headerName, cell.getColumnIndex());
                        break;
                    }
                }
            }
        }

        if (headerMap.isEmpty()) {
            throw new NoExcelColumnAnnotationsException(type.getSimpleName() + " DTO에 ExcelColumn 어노테이션이 존재하지 않습니다.");
        }

        return headerMap;
    }

    private static void setFieldValue(Field field, Object instance, Cell cell) throws IllegalAccessException {
        if (cell == null) {
            if (field.getType().isPrimitive()) {
                throw new IllegalArgumentException(field.getName() + " 필드는 primitive 타입으로 null을 할당할 수 없습니다.");
            }
            field.set(instance, null);
            return;
        }

        Class<?> fieldType = field.getType();
        ExcelColumn excelColumn = field.getAnnotation(ExcelColumn.class);
        String separator = excelColumn.separator();
        String cellValue = getCellValueAsString(cell).trim();

        try {
            CellValueSetter setter = CELL_VALUE_SETTERS.get(fieldType);
            if (setter != null) {
                field.set(instance, convertValue(cellValue, fieldType));
            } else if (fieldType.isArray() && fieldType.getComponentType() == String.class && !separator.isEmpty()) {
                if (!cellValue.isEmpty()) {
                    field.set(instance, cellValue.split(separator));
                }
            } else if (List.class.isAssignableFrom(fieldType) && !separator.isEmpty()) {
                if (!cellValue.isEmpty()) {
                    String[] values = cellValue.split(separator);
                    Type genericType = field.getGenericType();
                    if (genericType instanceof ParameterizedType parameterizedType) {
                        Type actualTypeArgument = parameterizedType.getActualTypeArguments()[0];
                        if (actualTypeArgument instanceof Class<?> elementType) {
                            List<?> convertedList = Arrays.stream(values)
                                    .map(value -> convertValue(value.trim(), elementType))
                                    .collect(Collectors.toList());
                            field.set(instance, convertedList);
                        }
                    }
                }
            } else {
                // 지원하지 않는 타입에 대한 처리 (예외 던지기 또는 로깅)
                log.error("지원하지 않는 필드 타입: {}", fieldType.getName());
            }
        } catch (Exception e) {
            log.error("{} 필드 값 설정 오류: {} (CellValue: )", field.getName(), e.getMessage());
            throw new IllegalStateException(field.getName() + " 필드 값 변환 중 오류 발생: " + e.getMessage());
        }
    }



    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        CellType cellType = cell.getCellType();
        if (cellType == CellType.FORMULA) {
            cellType = cell.getCachedFormulaResultType(); // 수식의 결과 타입 가져오기
        }

        if (cellType == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cellType == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        } else if (cellType == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        } else if (cellType == CellType.BLANK) {
            return "";
        } else if (cellType == CellType.ERROR) {
            return ""; // or throw 하기
        } else {
            return "";
        }
    }

    private static Object convertValue(String value, Class<?> targetType) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            if (targetType == String.class) {
                return value.trim();
            } else if (targetType == Integer.class || targetType == int.class) {
                return Integer.parseInt(value.trim());
            } else if (targetType == Long.class || targetType == long.class) {
                try {
                    return Long.parseLong(value.trim());
                } catch (NumberFormatException e) {
                    return new BigDecimal(value.trim()).longValue(); // 지수 표현식 처리
                }
            } else if (targetType == Double.class || targetType == double.class) {
                return Double.parseDouble(value.trim());
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                return Boolean.parseBoolean(value.trim());
            } else if (targetType == BigDecimal.class) {
                return new BigDecimal(value.trim());
            }
            return null; // 지원하지 않는 타입
        } catch (NumberFormatException e) {
            log.warn("{} 타입 변환 실패 ({}): {}", targetType.getSimpleName(), value.trim(), e.getMessage());
            throw new UserDefinedException(targetType.getSimpleName() + " 타입 변환 실패 ("+value.trim()+"): "+e.getMessage());
        } catch (Exception e) {
            log.error("{} 타입 변환 중 오류 ({}): {}", targetType.getSimpleName(), value.trim(), e.getMessage());
            return new UserDefinedException(targetType.getSimpleName() + " 타입 변환 중 오류 ("+value.trim()+"): "+e.getMessage());
        }
    }

}
