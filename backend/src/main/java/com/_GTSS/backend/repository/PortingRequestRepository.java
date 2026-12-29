package com._GTSS.backend.repository;

import com._GTSS.backend.entity.PortingRequest;
import com._GTSS.backend.utils.PortingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PortingRequestRepository extends JpaRepository<PortingRequest, Long> {
    boolean existsByPhoneNumberAndStatus(
            String phoneNumber,
            PortingStatus status
    );

//    @Query("""
//        select r
//        from PortingRequest r
//        where (:status is null or r.status = :status)
//          and (
//              r.status = com._GTSS.backend.utils.PortingStatus.ACCEPTED
//              or r.donor.id = :operatorId
//              or r.recipient.id = :operatorId
//          )
//        """)
//    Page<PortingRequest> findVisible(
//            @Param("operatorId") Integer operatorId,
//            @Param("status") PortingStatus status,
//            Pageable pageable
//    );

    @Query("""
        select r
        from PortingRequest r
        where (:status is null or r.status = :status)
          and (
              r.status = com._GTSS.backend.utils.PortingStatus.ACCEPTED
              or r.donor.id = :operatorId
              or r.recipient.id = :operatorId
          )
        """)
    Page<PortingRequest> findVisible(
            @Param("operatorId") Integer operatorId,
            @Param("status") PortingStatus status,
            Pageable pageable
    );

    @Query("""
        select r
        from PortingRequest r
        where r.id = :id
          and (
              r.status = com._GTSS.backend.utils.PortingStatus.ACCEPTED
              or r.donor.id = :operatorId
              or r.recipient.id = :operatorId
          )
        """)
    Optional<PortingRequest> findVisibleById(
            @Param("id") Long id,
            @Param("operatorId") Integer operatorId
    );

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
        update PortingRequest r
           set r.status = :canceled,
               r.updatedAt = :now,
               r.version = r.version + 1
         where r.status = :pending
           and r.createdAt <= :cutoff
        """)
    int cancelExpired(
            @Param("pending") PortingStatus pending,
            @Param("canceled") PortingStatus canceled,
            @Param("cutoff") Instant cutoff,
            @Param("now") Instant now
    );
}
