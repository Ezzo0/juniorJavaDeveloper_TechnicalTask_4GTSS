package com._GTSS.backend.repository;

import com._GTSS.backend.entity.PortingRequest;
import com._GTSS.backend.utils.PortingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortingRequestRepository extends JpaRepository<PortingRequest, Long> {
    boolean existsByPhoneNumberAndStatus(
            String phoneNumber,
            PortingStatus status
    );
}
