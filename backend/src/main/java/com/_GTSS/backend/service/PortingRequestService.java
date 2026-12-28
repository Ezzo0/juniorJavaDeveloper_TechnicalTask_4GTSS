package com._GTSS.backend.service;

import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;

public interface PortingRequestService {

    public PortingRequestResponse submit(Operator recipient, CreatePortingRequest request);
}
