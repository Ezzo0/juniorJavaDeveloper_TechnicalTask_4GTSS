package com._GTSS.backend.service;

import com._GTSS.backend.dto.NumberStatusResponse;

public interface NumberLookupService {
    NumberStatusResponse getStatus(String phoneNumber);
}
