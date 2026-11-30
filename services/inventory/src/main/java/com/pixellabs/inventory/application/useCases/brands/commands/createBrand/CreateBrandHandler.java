package com.pixellabs.inventory.application.useCases.brands.commands.createBrand;

import com.pixellabs.inventory.domain.brandAggregate.Brand;
import com.pixellabs.inventory.domain.brandAggregate.BrandRepository;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Service
@RequiredArgsConstructor
public class CreateBrandHandler {
	private final BrandRepository brandRepository;

	@CacheEvict(value = "brands", allEntries = true)
	@Transactional
	public Brand handle(@Valid CreateBrandCommand command)
			throws InventoryDomainException, BadRequestException {
		Brand brand = new Brand(command.name());
		log.info("Creating brand - Brand: {}", brand);
		return brandRepository.save(brand);
	}
}
