package com.pixellabs.inventory.application.useCases.variants.commands.deleteVariant;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.variantAggregate.Variant;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.variantAggregate.VariantRepository;

import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class DeleteVariantHandler {
	private final VariantRepository variantRepository;

	@CacheEvict(value = "variants", key = "#command.id()")
	@Transactional
	public void handle(@Valid DeleteVariantCommand command)
			throws InventoryDomainException, NotFoundException {
		Variant variant = variantRepository.findById(command.id())
				.orElseThrow(() -> new NotFoundException("Variant not found."));
		variantRepository.delete(variant);
	}
}
