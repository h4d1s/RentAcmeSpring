package com.pixellabs.inventory.application.useCases.vehicles.commands.createVehicle;

import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.vehicleAggregate.Vehicle;
import com.pixellabs.inventory.domain.vehicleAggregate.VehicleRepository;
import com.pixellabs.inventory.domain.vehicleAggregate.VehicleStatus;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class CreateVehicleHandler {
	private final VehicleRepository vehicleRepository;

	@CacheEvict(value = "vehicles", allEntries = true)
	@Transactional
	public Vehicle handle(@Valid CreateVehicleCommand command)
			throws InventoryDomainException, BadRequestException {
		Vehicle vehicle = new Vehicle(
			command.rentalPricePerDay(),
			command.registrationPlates(),
			VehicleStatus.AVAILABLE,
			command.mileageKm()
		);
		return vehicleRepository.save(vehicle);
	}
}
