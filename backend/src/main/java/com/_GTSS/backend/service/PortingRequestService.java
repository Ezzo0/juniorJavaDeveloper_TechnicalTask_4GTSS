package com._GTSS.backend.service;

import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PortingRequestService {

    public PortingRequestResponse submit(Operator recipient, CreatePortingRequest request);
    PortingRequestResponse accept(Long requestId, Operator caller);
    PortingRequestResponse reject(Long requestId, Operator caller);
    Page<PortingRequestResponse> findAll(
            Operator caller,
            Pageable pageable
    );
    PortingRequestResponse findById(Long id, Operator caller);
}
