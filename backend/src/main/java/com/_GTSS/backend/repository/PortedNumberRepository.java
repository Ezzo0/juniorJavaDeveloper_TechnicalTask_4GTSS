package com._GTSS.backend.repository;

import com._GTSS.backend.entity.PortedNumber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PortedNumberRepository extends JpaRepository<PortedNumber, String> {
    Optional<PortedNumber> findByPhoneNumber(String phoneNumber);
}
