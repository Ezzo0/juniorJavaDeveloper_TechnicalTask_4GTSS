package com._GTSS.backend.scheduler;

import com._GTSS.backend.config.PortingProperties;
import com._GTSS.backend.repository.PortingRequestRepository;
import com._GTSS.backend.utils.PortingStatus;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Component
@AllArgsConstructor
@Slf4j
public class PortingRequestCancellationTask {

    private final PortingRequestRepository portingRequestRepository;
    private final PortingProperties portingProperties;
    private final Clock clock;

    @Scheduled(fixedDelayString = "${porting.cancel-interval:10s}")
    @Transactional
    public void cancelExpiredRequests() {
        Instant now = Instant.now(clock);
        Instant cutoff = now.minus(portingProperties.getTimeout());

        int canceled = portingRequestRepository.cancelExpired(
                PortingStatus.PENDING,
                PortingStatus.CANCELED,
                cutoff,
                now
        );

        if (canceled > 0) {
            log.info("Canceled {} expired porting requests", canceled);
        }
    }
}