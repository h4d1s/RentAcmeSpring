package com.pixellabs.inventory.application.useCases.variants.commands.createVariant;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.modelAggregate.Model;
import com.pixellabs.inventory.domain.modelAggregate.ModelRepository;
import com.pixellabs.inventory.domain.variantAggregate.Variant;
import com.pixellabs.inventory.domain.variantAggregate.VariantRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class CreateVariantHandler {
	private final VariantRepository variantRepository;
	private final ModelRepository modelRepository;

	@CacheEvict(value = "variants", allEntries = true)
	@Transactional
	public Variant handler(@Valid CreateVariantCommand command)
			throws NotFoundException, InventoryDomainException {
		Model model = modelRepository.findById(command.modelId())
				.orElseThrow(() -> new NotFoundException("Model not found."));

		Variant variant = new Variant(
			command.name(),
			command.gearbox(),
			command.fuelType(),
			command.power(),
			command.engineSize(),
			model
		);
		return variantRepository.save(variant);
	}
}
