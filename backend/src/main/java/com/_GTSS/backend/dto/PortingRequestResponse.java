package com._GTSS.backend.dto;

import com._GTSS.backend.utils.PortingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PortingRequestResponse {

    private Long id;
    private String phoneNumber;
    private String donor;
    private String recipient;
    private PortingStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
