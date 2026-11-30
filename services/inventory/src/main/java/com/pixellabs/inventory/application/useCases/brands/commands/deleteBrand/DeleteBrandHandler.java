package com.pixellabs.inventory.application.useCases.brands.commands.deleteBrand;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.brandAggregate.Brand;
import com.pixellabs.inventory.domain.brandAggregate.BrandRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class DeleteBrandHandler {
	private final BrandRepository brandRepository;

	@CacheEvict(value = "brands", key = "#command.id()")
	@Transactional
	public void handle(@Valid DeleteBrandCommand command) throws NotFoundException {
		Brand brand = brandRepository.findById(command.id())
				.orElseThrow(() -> new NotFoundException("Brand not found."));
		brandRepository.delete(brand);
	}
}
