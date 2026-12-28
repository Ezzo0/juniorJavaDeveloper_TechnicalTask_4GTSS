package com._GTSS.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "ported_numbers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortedNumber {

    @Id
    @Column(name = "phone_number", length = 11)
    private String phoneNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "current_operator_id", nullable = false)
    private Operator currentOperator;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
