package com.pixellabs.inventory.application.useCases.variants.commands.updateVariant;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.modelAggregate.Model;
import com.pixellabs.inventory.domain.modelAggregate.ModelRepository;
import com.pixellabs.inventory.domain.variantAggregate.Variant;
import com.pixellabs.inventory.domain.variantAggregate.VariantRepository;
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
public class UpdateVariantHandler {
	private final VariantRepository variantRepository;
	private final ModelRepository modelRepository;

	@CacheEvict(value = "variants", key = "#id")
	@Transactional
	public Variant handle(@NotNull UUID id, @Valid UpdateVariantCommand command)
            throws NotFoundException, InventoryDomainException, BadRequestException {
		Variant variant = variantRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Variant not found."));
		variant.rename(command.name());
		variant.updateGearbox(command.gearbox());
		variant.updateFuelType(command.fuelType());
		variant.updatePower(command.power());
		variant.updateEngineSize(command.engineSize());

		Model model = modelRepository.findById(command.modelId())
				.orElseThrow(() -> new NotFoundException("Model not found."));
		variant.assignToModel(model);

		return variantRepository.save(variant);
	}
}
