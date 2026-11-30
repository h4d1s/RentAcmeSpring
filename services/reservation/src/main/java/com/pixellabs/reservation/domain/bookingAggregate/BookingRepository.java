package com.pixellabs.reservation.domain.bookingAggregate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository
    extends JpaRepository<Booking, UUID>,
        JpaSpecificationExecutor<Booking> {
    boolean existsByIdAndUserId(UUID id, UUID userId);

    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        FROM Booking b
        WHERE b.vehicleId = :vehicleId
          AND b.status = :status
          AND b.pickupAt < :returnAt
          AND b.returnAt > :pickupAt
        """)
    boolean isVehicleReserved(
        UUID vehicleId,
        Instant pickupAt,
        Instant returnAt,
        BookingStatus status
    );

    @Query("""
        SELECT b.id FROM Booking b
        WHERE b.status = :status
          AND b.returnAt < :cutoff
        """)
    List<UUID> findIdsToMarkOverdue(
        @Param("status") BookingStatus status,
        @Param("cutoff") Instant cutoff,
        Pageable pageable
    );

    @Query("""
        SELECT b.id FROM Booking b
        WHERE b.status = :status
          AND b.pickupAt < :cutoff
        """)
    List<UUID> findIdsToMarkNoShow(
        @Param("status") BookingStatus status,
        @Param("cutoff") Instant cutoff,
        Pageable pageable
    );
}
