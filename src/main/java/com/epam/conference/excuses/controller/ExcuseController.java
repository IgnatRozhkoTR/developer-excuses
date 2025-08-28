package com.epam.conference.excuses.controller;

import com.epam.conference.excuses.dto.ErrorResponse;
import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.enums.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ExcuseController {

    private final ExcuseService excuseService;

    @GetMapping("/excuses")
    public ResponseEntity<?> getExcuse(
            @RequestParam(value = "category", required = false) String categoryParam,
            HttpServletRequest request) {

        try {
            ExcuseCategory category = null;
            
            if (categoryParam != null) {
                // Manual validation and conversion
                try {
                    category = ExcuseCategory.valueOf(categoryParam.toUpperCase());
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid category parameter: {}", categoryParam);
                    ErrorResponse errorResponse = ErrorResponse.builder()
                            .message(String.format("Invalid value '%s' for parameter 'category'. Expected one of: %s",
                                    categoryParam, java.util.Arrays.toString(ExcuseCategory.values())))
                            .path(request.getRequestURI())
                            .status(HttpStatus.BAD_REQUEST.value())
                            .build();
                    return ResponseEntity.badRequest()
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(errorResponse);
                }
            }
            
            ExcuseResponse response = excuseService.generateExcuse(category);
            return ResponseEntity.ok(response);
            
        } catch (Exception ex) {
            // Catch all exceptions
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
}