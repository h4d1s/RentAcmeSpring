package com.pixellabs.inventory.application.useCases.models.commands.createModel;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.brandAggregate.Brand;
import com.pixellabs.inventory.domain.brandAggregate.BrandRepository;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.modelAggregate.Model;
import com.pixellabs.inventory.domain.modelAggregate.ModelRepository;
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
public class CreateModelHandler {
	private final BrandRepository brandRepository;
	private final ModelRepository modelRepository;

	@CacheEvict(value = "models", allEntries = true)
	@Transactional
	public Model handle(@Valid CreateModelCommand command)
			throws InventoryDomainException, BadRequestException {
		Brand brand = brandRepository.findById(command.brandId())
			.orElseThrow(() -> new NotFoundException("Brand not found."));
		Model newModel = new Model(
			command.name(),
			command.yearOfProduction(),
			command.numberOfSeats(),
			command.category(),
			brand
		);
		return modelRepository.save(newModel);
	}
}
