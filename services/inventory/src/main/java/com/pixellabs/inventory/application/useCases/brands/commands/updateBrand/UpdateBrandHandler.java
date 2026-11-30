package com.pixellabs.inventory.application.useCases.brands.commands.updateBrand;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.brandAggregate.Brand;
import com.pixellabs.inventory.domain.brandAggregate.BrandRepository;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateBrandHandler {
	private final BrandRepository brandRepository;

	@CacheEvict(value = "brands", key = "#id")
	@Transactional
	public Brand handle(@NotNull UUID id, @Valid UpdateBrandCommand command)
			throws InventoryDomainException, BadRequestException, NotFoundException {
		Brand brand = brandRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Brand not found."));
		brand.rename(command.name());
		return brandRepository.save(brand);
	}
}
