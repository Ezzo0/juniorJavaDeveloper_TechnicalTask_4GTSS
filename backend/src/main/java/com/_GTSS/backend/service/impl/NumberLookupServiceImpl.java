package com._GTSS.backend.service.impl;

import com._GTSS.backend.dto.NumberStatusResponse;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.entity.PortedNumber;
import com._GTSS.backend.exception.BadRequestException;
import com._GTSS.backend.repository.OperatorRepository;
import com._GTSS.backend.repository.PortedNumberRepository;
import com._GTSS.backend.service.NumberLookupService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class NumberLookupServiceImpl implements NumberLookupService {

    private final PortedNumberRepository portedNumberRepository;
    private final OperatorRepository operatorRepository;

    @Override
    @Transactional(readOnly = true)
    public NumberStatusResponse getStatus(String phoneNumber) {
        if (phoneNumber == null
                || !phoneNumber.matches("01[012]\\d{8}")) {
            throw new BadRequestException("Invalid phone number");
        }

        String originalCode = switch (phoneNumber.substring(0, 3)) {
            case "010" -> "vodafone";
            case "011" -> "etisalat";
            case "012" -> "orange";
            default -> throw new BadRequestException(
                    "Phone number is outside the supported ranges"
            );
        };

        Operator original =
                operatorRepository.findByCode(originalCode)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Operator range is not configured"
                                ));

        Operator current = portedNumberRepository
                .findByPhoneNumber(phoneNumber)
                .map(PortedNumber::getCurrentOperator)
                .orElse(original);

        boolean ported =
                !original.getId().equals(current.getId());

        return new NumberStatusResponse(
                phoneNumber,
                original.getCode(),
                current.getCode(),
                ported
        );
    }
}
