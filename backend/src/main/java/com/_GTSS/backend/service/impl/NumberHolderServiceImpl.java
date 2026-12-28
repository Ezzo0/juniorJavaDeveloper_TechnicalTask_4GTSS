package com._GTSS.backend.service.impl;

import com._GTSS.backend.service.NumberHolderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com._GTSS.backend.entity.Operator;
import com._GTSS.backend.entity.PortedNumber;
import com._GTSS.backend.exception.BadRequestException;
import com._GTSS.backend.repository.OperatorRepository;
import com._GTSS.backend.repository.PortedNumberRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class NumberHolderServiceImpl implements NumberHolderService {

    private final PortedNumberRepository portedNumberRepository;
    private final OperatorRepository operatorRepository;

    public Operator getCurrentHolder(String phoneNumber) {
        PortedNumber portedNumber =
                portedNumberRepository.findByPhoneNumber(phoneNumber).orElse(null);

        if (portedNumber != null) {
            return portedNumber.getCurrentOperator();
        }

        String rangeOwnerCode = switch (phoneNumber.substring(0, 3)) {
            case "010" -> "vodafone";
            case "012" -> "orange";
            case "011" -> "etisalat";
            default -> throw new BadRequestException(
                    "Phone number is outside the supported ranges"
            );
        };

        return operatorRepository.findByCode(rangeOwnerCode)
                .orElseThrow(() ->
                        new BadRequestException("Operator range is not configured"));
    }
}
