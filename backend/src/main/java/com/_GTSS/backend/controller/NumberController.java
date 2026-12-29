package com._GTSS.backend.controller;

import com._GTSS.backend.common.annotation.CurrentOperator;
import com._GTSS.backend.dto.NumberStatusResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.service.NumberLookupService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/numbers")
@AllArgsConstructor
public class NumberController {

    private final NumberLookupService numberLookupService;

    @GetMapping("/{phoneNumber}")
    public ResponseEntity<NumberStatusResponse> getStatus(
            @CurrentOperator Operator caller,
            @PathVariable String phoneNumber) {

        return ResponseEntity.ok(
                numberLookupService.getStatus(phoneNumber)
        );
    }
}
