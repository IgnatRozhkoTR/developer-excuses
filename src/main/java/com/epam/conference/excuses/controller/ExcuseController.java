package com.epam.conference.excuses.controller;

import com.epam.conference.excuses.dto.ExcuseResponse;
import com.epam.conference.excuses.model.ExcuseCategory;
import com.epam.conference.excuses.service.ExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ExcuseController {

    private final ExcuseService excuseService;

    @GetMapping("/excuses")
    public ResponseEntity<ExcuseResponse> getExcuse(
            @RequestParam(value = "category", required = false) ExcuseCategory category) {

        try {
            ExcuseResponse response = excuseService.generateExcuse(category);
            return ResponseEntity.ok(response);
        } catch (Exception error) {
            log.error("Error generating excuse for category: {}", category, error);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}