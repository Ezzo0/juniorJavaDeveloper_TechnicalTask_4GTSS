package com._GTSS.backend.service.impl;

import com._GTSS.backend.config.PortingProperties;
import com._GTSS.backend.dto.CreatePortingRequest;
import com._GTSS.backend.dto.PortingRequestResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.entity.PortedNumber;
import com._GTSS.backend.entity.PortingRequest;
import com._GTSS.backend.exception.ConflictException;
import com._GTSS.backend.exception.NotFoundException;
import com._GTSS.backend.mapper.PortingRequestMapper;
import com._GTSS.backend.repository.PortedNumberRepository;
import com._GTSS.backend.repository.PortingRequestRepository;
import com._GTSS.backend.service.NumberHolderService;
import com._GTSS.backend.service.PortingRequestService;
import com._GTSS.backend.utils.PortingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortingRequestServiceImpl implements PortingRequestService {

    private final PortingRequestRepository portingRequestRepository;
    private final PortedNumberRepository portedNumberRepository;
    private final NumberHolderService numberHolderService;
    private final Clock clock;
    private final PortingProperties portingProperties;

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

    @Override
    @Transactional
    public PortingRequestResponse accept(Long requestId, Operator caller) {
        PortingRequest request = portingRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new NotFoundException("Porting request not found"));

        Instant now = Instant.now(clock);
        request.accept(caller, now, portingProperties.getTimeout());

        PortedNumber portedNumber =
                portedNumberRepository.findByPhoneNumber(request.getPhoneNumber())
                        .orElseGet(() -> PortedNumber.builder()
                                .phoneNumber(request.getPhoneNumber())
                                .build());

        portedNumber.setCurrentOperator(request.getRecipient());
        portedNumber.setUpdatedAt(now);

        portedNumberRepository.save(portedNumber);

        return PortingRequestMapper.toResponse(
                portingRequestRepository.save(request)
        );
    }

    @Override
    @Transactional
    public PortingRequestResponse reject(Long requestId, Operator caller) {
        PortingRequest request = portingRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new NotFoundException("Porting request not found"));

        Instant now = Instant.now(clock);
        request.reject(caller, now, portingProperties.getTimeout());

        return PortingRequestMapper.toResponse(
                portingRequestRepository.save(request)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PortingRequestResponse> findAll(
            Operator caller,
            PortingStatus status,
            Pageable pageable) {

        return portingRequestRepository
                .findVisible(caller.getId(), status, pageable)
                .map(PortingRequestMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PortingRequestResponse findById(
            Long id,
            Operator caller) {

        PortingRequest request = portingRequestRepository
                .findVisibleById(id, caller.getId())
                .orElseThrow(() ->
                        new NotFoundException("Porting request not found"));

        return PortingRequestMapper.toResponse(request);
    }
}
