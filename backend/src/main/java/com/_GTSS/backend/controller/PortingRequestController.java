package com._GTSS.backend.controller;

import com._GTSS.backend.common.annotation.CurrentOperator;
import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.service.PortingRequestService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/porting-requests")
public class PortingRequestController {

    private final PortingRequestService portingRequestService;

    @PostMapping
    public ResponseEntity<PortingRequestResponse> create(
            @CurrentOperator Operator recipient,
            @Valid @RequestBody CreatePortingRequest request) {

        PortingRequestResponse response =
                portingRequestService.submit(recipient, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
