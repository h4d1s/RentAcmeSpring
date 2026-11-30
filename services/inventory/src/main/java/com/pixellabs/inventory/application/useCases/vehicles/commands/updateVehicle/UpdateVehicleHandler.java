package com.pixellabs.inventory.application.useCases.vehicles.commands.updateVehicle;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.vehicleAggregate.Vehicle;
import com.pixellabs.inventory.domain.vehicleAggregate.VehicleRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class UpdateVehicleHandler {
	private final VehicleRepository vehicleRepository;

	@CacheEvict(value = "vehicles", key = "#id")
	@Transactional
	public Vehicle handle(@NotNull UUID id, @Valid UpdateVehicleCommand command)
            throws NotFoundException, InventoryDomainException, BadRequestException {
		Vehicle vehicle = vehicleRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Vehicle not found."));
		vehicle.updateRegistrationPlates(command.registrationPlates());
		vehicle.updateRentalPrice(command.rentalPricePerDay());
		return vehicleRepository.save(vehicle);
	}
}
