package com._GTSS.backend.service;

import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.utils.PortingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PortingRequestService {

    public PortingRequestResponse submit(Operator recipient, CreatePortingRequest request);
    public PortingRequestResponse accept(Long requestId, Operator caller);
    public PortingRequestResponse reject(Long requestId, Operator caller);
    public Page<PortingRequestResponse> findAll(
            Operator caller,
            PortingStatus status,
            Pageable pageable
    );
    public PortingRequestResponse findById(Long id, Operator caller);
}
