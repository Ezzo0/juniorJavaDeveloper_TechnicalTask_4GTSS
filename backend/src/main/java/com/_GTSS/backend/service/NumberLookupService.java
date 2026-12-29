package com._GTSS.backend.service;

import com._GTSS.backend.dto.NumberStatusResponse;

public interface NumberLookupService {
    public NumberStatusResponse getStatus(String phoneNumber);
}
