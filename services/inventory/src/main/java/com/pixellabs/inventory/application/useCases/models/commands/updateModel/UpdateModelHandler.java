package com.pixellabs.inventory.application.useCases.models.commands.updateModel;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.modelAggregate.Model;
import com.pixellabs.inventory.domain.modelAggregate.ModelRepository;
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
public class UpdateModelHandler {
	private final ModelRepository modelRepository;

	@CacheEvict(value = "models", key = "#id")
	@Transactional
	public Model handle(@NotNull UUID id, @Valid UpdateModelCommand command)
			throws NotFoundException, InventoryDomainException, BadRequestException {
		Model model = modelRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Model not found."));
		model.rename(command.name());
		model.updateYearOfProduction(command.yearOfProduction());
		model.updateNumberOfSeats(command.numberOfSeats());
		model.updateCategory(command.category());

		return modelRepository.save(model);
	}
}
