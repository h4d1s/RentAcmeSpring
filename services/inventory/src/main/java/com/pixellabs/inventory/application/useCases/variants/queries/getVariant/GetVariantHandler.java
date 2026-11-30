package com.pixellabs.inventory.application.useCases.variants.queries.getVariant;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.pixellabs.inventory.domain.variantAggregate.Variant;
import com.pixellabs.inventory.domain.variantAggregate.VariantRepository;

import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class GetVariantHandler {
	private final VariantRepository variantRepository;

	@Cacheable(value = "variants", key = "#query.id()")
	@Transactional
	public Variant handle(@Valid GetVariantQuery query) throws NotFoundException {
		return variantRepository.findById(query.id())
				.orElseThrow(() -> new NotFoundException("Variant not found."));
	}
}
