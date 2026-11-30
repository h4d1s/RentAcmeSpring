package com.pixellabs.reservation.infrastructure.schedulers;

import com.pixellabs.reservation.application.useCases.bookings.commands.markBookingNoShow.MarkBookingNoShowCommand;
import com.pixellabs.reservation.application.useCases.bookings.commands.markBookingNoShow.MarkBookingNoShowHandler;
import com.pixellabs.reservation.application.useCases.bookings.commands.markBookingOverdue.MarkBookingOverdueCommand;
import com.pixellabs.reservation.application.useCases.bookings.commands.markBookingOverdue.MarkBookingOverdueHandler;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.bookingAggregate.BookingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingScheduler {
    private static final int BATCH_SIZE = 200;
    private final BookingRepository bookingRepository;
    private final MarkBookingNoShowHandler markBookingNoShowHandler;
    private final MarkBookingOverdueHandler markBookingOverdueHandler;

    @Scheduled(cron = "0 0 1 * * *", zone = "UTC")
    public void processDailyTransitions() {
        Instant now = Instant.now();
        processOverdue(now);
        processNoShows(now);
    }

    private void processOverdue(Instant returnCutoff) {
        List<UUID> ids;
        do {
            ids = bookingRepository.findIdsToMarkOverdue(
                BookingStatus.ACTIVE,
                returnCutoff,
                PageRequest.of(0, BATCH_SIZE)
            );
            for (UUID id : ids) {
                try {
                    markBookingOverdueHandler.handle(new MarkBookingOverdueCommand(id));
                } catch (Exception ex) {
                    log.error("Failed to mark booking {} as OVERDUE", id, ex);
                }
            }
        } while (!ids.isEmpty());
    }

    private void processNoShows(Instant pickupCutoff) {
        List<UUID> ids;
        do {
            ids = bookingRepository.findIdsToMarkNoShow(
                BookingStatus.CONFIRMED,
                pickupCutoff,
                PageRequest.of(0, BATCH_SIZE)
            );
            for (UUID id : ids) {
                try {
                    markBookingNoShowHandler.handle(new MarkBookingNoShowCommand(id));
                } catch (Exception ex) {
                    log.error("Failed to mark booking {} as NO_SHOW", id, ex);
                }
            }
        } while (!ids.isEmpty());
    }
}
