package com.epam.conference.excuses.exception;

import com.epam.conference.excuses.dto.ErrorResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String parameterName = ex.getName();
        String invalidValue = String.valueOf(ex.getValue());

        log.warn("Invalid {} parameter: {}", parameterName, invalidValue);

        String message;
        if ("category".equals(parameterName) && ex.getRequiredType() == ExcuseCategory.class) {
            message = String.format("Invalid value '%s' for parameter 'category'. Expected one of: %s",
                    invalidValue, Arrays.toString(ExcuseCategory.values()));
        } else {
            message = String.format("Invalid value '%s' for parameter '%s'", invalidValue, parameterName);
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(message)
                .path(request.getRequestURI())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();

        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        log.error("Error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message("An error occurred")
                .path(request.getRequestURI())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorResponse);
    }
}