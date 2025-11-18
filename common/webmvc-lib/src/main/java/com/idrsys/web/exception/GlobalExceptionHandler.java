package com.idrsys.web.exception;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = IllegalArgumentException.class)
    @ResponseBody
    public ErrorMessage illegalArgumentExceptionHandler(IllegalArgumentException ex) {
        log.error(stackTraceToString(ex));
        ErrorMessage error = new ErrorMessage("InvalidParameter", ex.getMessage());
        return error;
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = IllegalStateException.class)
    @ResponseBody
    public ErrorMessage illegalStateExceptionHandler(IllegalStateException ex) {
        log.error(stackTraceToString(ex));
        ErrorMessage error = new ErrorMessage("InvalidState", ex.getMessage());
        return error;
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = BadSqlGrammarException.class)
    @ResponseBody
    public ErrorMessage sqlExceptionHandler(BadSqlGrammarException ex) {
        log.error(stackTraceToString(ex));
        ErrorMessage error = new ErrorMessage("QUERY", "처리 중 오류가 발생했습니다.");
        return error;
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = UserDefinedException.class)
    @ResponseBody
    public ErrorMessage userDefExceptionHandler(UserDefinedException ex) {
        log.error(stackTraceToString(ex));
        ErrorMessage error = StringUtils.isBlank(ex.getErrorCode()) ? new ErrorMessage("USERERR", ex.getMessage()) : new ErrorMessage(ex.getErrorCode(), "USERERR", ex.getMessage());
        return error;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    @ResponseBody
    public ErrorFieldMessages methodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.error(stackTraceToString(ex));
        Map<String, String> detailFieldErrors = ex.getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

        List<String> errors = detailFieldErrors.entrySet().stream()
                .map(entry -> entry.getValue())
                .toList();

        ErrorFieldMessages error = new ErrorFieldMessages("VALIDATION", errors, detailFieldErrors);
        return error;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = MaxUploadSizeExceededException.class)
    @ResponseBody
    public ErrorMessage maxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        log.error(stackTraceToString(ex));
        ErrorMessage error = new ErrorMessage("UPLD_SIZE_EXD", "업로드한 파일이 너무 큽니다.");
        return error;
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ErrorMessage javaExceptionHandler(Exception ex) {
        log.error("처리하지 않은 예외 발생 : {}", stackTraceToString(ex));
        ErrorMessage error = new ErrorMessage("ERROR", "처리 중 오류가 발생했습니다.");

        return error;
    }

    private String stackTraceToString(Exception ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
