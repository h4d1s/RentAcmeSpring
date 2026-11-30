package com.pixellabs.reservation.api.controllers;

import java.net.URI;
import java.util.UUID;

import com.pixellabs.reservation.application.useCases.bookings.commands.pickupBooking.PickupBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.commands.returnBooking.ReturnBookingCommand;
import com.pixellabs.reservation.application.useCases.bookings.commands.returnBooking.ReturnBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.queries.getBooking.GetBookingQuery;
import com.pixellabs.reservation.application.useCases.bookings.queries.getBookingList.GetBookingListQuery;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.pixellabs.reservation.application.useCases.bookings.commands.cancelBooking.CancelBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.commands.completeBooking.CompleteBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.queries.getBooking.GetBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.queries.getBookingList.GetBookingListHandler;
import com.pixellabs.reservation.application.useCases.bookings.commands.reserveBooking.ReserveBookingHandler;
import com.pixellabs.reservation.application.useCases.bookings.commands.reserveBooking.ReserveBookingCommand;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {
	private final CancelBookingHandler cancelBookingHandler;
	private final CompleteBookingHandler completeBookingHandler;
	private final GetBookingHandler getBookingHandler;
	private final GetBookingListHandler getBookingListHandler;
	private final ReserveBookingHandler reserveBookingHandler;
	private final PickupBookingHandler pickupBookingHandler;
	private final ReturnBookingHandler returnBookingHandler;
	
	@GetMapping
	@PreAuthorize("@bookingAuthorization.canViewAll(authentication)")
	public Page<Booking> getBookings(@Valid GetBookingListQuery query)
			throws NotFoundException {
		return getBookingListHandler.handle(query);
	}
	
	@GetMapping("/{id}")
	@PreAuthorize("@bookingAuthorization.canView(authentication, #id)")
	public ResponseEntity<Booking> getBooking(@PathVariable("id") UUID id)
			throws NotFoundException {
		Booking booking = getBookingHandler.handle(new GetBookingQuery(id));
		return ResponseEntity.ok(booking);
	}
	
	@PostMapping
	@PreAuthorize("@bookingAuthorization.canReserve(authentication)")
	public ResponseEntity<Booking> reserve(
		@Valid @RequestBody ReserveBookingCommand command)
            throws Exception {
		Booking booking = reserveBookingHandler.handle(command);
		String location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(booking.getId())
                .toString();
		return ResponseEntity.created(URI.create(location)).body(booking);
	}

	@PostMapping("/{id}/pickup")
	@PreAuthorize("@bookingAuthorization.canPickup(authentication)")
	public ResponseEntity<Void> pickupBooking(
		@PathVariable UUID id) throws ReservationDomainException, BadRequestException {
		pickupBookingHandler.handle(id);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{id}/return")
	@PreAuthorize("@bookingAuthorization.canReturn(authentication)")
	public ResponseEntity<Void> returnBooking(
		@PathVariable UUID id,
		@Valid @RequestBody ReturnBookingCommand command)
		    throws ReservationDomainException, BadRequestException {
		returnBookingHandler.handle(id, command);
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("{id}/cancel")
	@PreAuthorize("@bookingAuthorization.canCancel(authentication, #id)")
	public ResponseEntity<Void> cancelBooking(
		@PathVariable("id") UUID id)
        throws NotFoundException, ReservationDomainException, BadRequestException {
		cancelBookingHandler.handle(id);
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("{id}/complete")
	@PreAuthorize("@bookingAuthorization.canComplete(authentication)")
	public ResponseEntity<Booking> completeBooking(
		@PathVariable("id") UUID id)
        throws NotFoundException, ReservationDomainException, BadRequestException {
		completeBookingHandler.handle(id);
		return ResponseEntity.ok().build();
	}
}
