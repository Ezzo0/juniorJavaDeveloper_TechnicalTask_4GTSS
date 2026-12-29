package com._GTSS.backend.controller;

import com._GTSS.backend.common.annotation.CurrentOperator;
import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.service.PortingRequestService;
import com._GTSS.backend.utils.PortingStatus;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/{id}/accept")
    public ResponseEntity<PortingRequestResponse> accept(
            @PathVariable Long id,
            @CurrentOperator Operator caller) {

        return ResponseEntity.ok(
                portingRequestService.accept(id, caller)
        );
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<PortingRequestResponse> reject(
            @PathVariable Long id,
            @CurrentOperator Operator caller) {

        return ResponseEntity.ok(
                portingRequestService.reject(id, caller)
        );
    }

    @GetMapping
    public ResponseEntity<Page<PortingRequestResponse>> findAll(
            @CurrentOperator Operator caller,
            @RequestParam(required = false) PortingStatus status,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
                portingRequestService.findAll(caller, status, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PortingRequestResponse> findById(
            @PathVariable Long id,
            @CurrentOperator Operator caller) {

        return ResponseEntity.ok(
                portingRequestService.findById(id, caller)
        );
    }
}
