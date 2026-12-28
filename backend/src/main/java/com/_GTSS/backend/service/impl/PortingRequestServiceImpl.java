package com._GTSS.backend.service.impl;

import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.entity.PortingRequest;
import com._GTSS.backend.exception.ConflictException;
import com._GTSS.backend.mapper.PortingRequestMapper;
import com._GTSS.backend.repository.PortingRequestRepository;
import com._GTSS.backend.service.NumberHolderService;
import com._GTSS.backend.service.PortingRequestService;
import com._GTSS.backend.utils.PortingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortingRequestServiceImpl implements PortingRequestService {

    private final PortingRequestRepository portingRequestRepository;
    private final NumberHolderService numberHolderService;
    private final Clock clock;

    @Transactional
    public PortingRequestResponse submit(
            Operator recipient,
            CreatePortingRequest request) {

        String phoneNumber = request.getPhoneNumber();

        Operator donor = numberHolderService.getCurrentHolder(phoneNumber);

        if (donor.getId().equals(recipient.getId())) {
            throw new ConflictException(
                    "Recipient already holds this phone number"
            );
        }

        if (portingRequestRepository.existsByPhoneNumberAndStatus(
                phoneNumber,
                PortingStatus.PENDING)) {
            throw new ConflictException(
                    "Phone number already has a pending porting request"
            );
        }

        Instant now = Instant.now(clock);

        PortingRequest portingRequest = PortingRequest.builder()
                .phoneNumber(phoneNumber)
                .donor(donor)
                .recipient(recipient)
                .status(PortingStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .version(0L)
                .build();

        try {
            PortingRequest saved =
                    portingRequestRepository.saveAndFlush(portingRequest);

            return PortingRequestMapper.toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                    "Phone number already has a pending porting request"
            );
        }
    }
}
