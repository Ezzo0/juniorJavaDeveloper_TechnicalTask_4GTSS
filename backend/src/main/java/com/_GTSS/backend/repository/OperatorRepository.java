package com._GTSS.backend.repository;

import com._GTSS.backend.entity.Operator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperatorRepository extends JpaRepository<Operator, Integer> {
    Optional<Operator> findByCode(String code);

    Optional<Operator> findByRangeStartLessThanEqualAndRangeEndGreaterThanEqual(
            String phoneNumber,
            String samePhoneNumber
    );
}
