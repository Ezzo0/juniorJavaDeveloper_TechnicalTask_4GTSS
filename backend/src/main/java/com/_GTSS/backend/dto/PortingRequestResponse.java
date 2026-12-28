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

    Long id;
    String phoneNumber;
    String donor;
    String recipient;
    PortingStatus status;
    Instant createdAt;
    Instant updatedA;
}
