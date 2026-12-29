package com._GTSS.backend.entity;

import com._GTSS.backend.exception.ConflictException;
import com._GTSS.backend.exception.ForbiddenException;
import com._GTSS.backend.utils.PortingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "porting_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_number", nullable = false, length = 11)
    private String phoneNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false)
    private Operator donor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Operator recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PortingStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void accept(Operator caller, Instant now, Duration timeout) {
        validateResponse(caller, now, timeout);
        this.status = PortingStatus.ACCEPTED;
        this.updatedAt = now;
    }

    public void reject(Operator caller, Instant now, Duration timeout) {
        validateResponse(caller, now, timeout);
        this.status = PortingStatus.REJECTED;
        this.updatedAt = now;
    }

    private void validateResponse(
            Operator caller,
            Instant now,
            Duration timeout) {

        if (!donor.getId().equals(caller.getId())) {
            throw new ForbiddenException("Only the donor can process this request");
        }

        if (status != PortingStatus.PENDING) {
            throw new ConflictException("Porting request is no longer pending");
        }

        Instant deadline = createdAt.plus(timeout);

        if (!now.isBefore(deadline)) {
            throw new ConflictException("Porting request has expired");
        }
    }
}
