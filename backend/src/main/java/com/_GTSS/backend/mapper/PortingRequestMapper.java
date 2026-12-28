package com._GTSS.backend.mapper;

import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.PortingRequest;

public final class PortingRequestMapper {

    public static PortingRequestResponse toResponse(PortingRequest request) {
        return new PortingRequestResponse(
                request.getId(),
                request.getPhoneNumber(),
                request.getDonor().getCode(),
                request.getRecipient().getCode(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
