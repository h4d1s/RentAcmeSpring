package com.pixellabs.inventory.application.useCases.vehicles.queries.searchVehicles;

import com.pixellabs.inventory.domain.modelAggregate.Category;
import com.pixellabs.inventory.domain.variantAggregate.Gearbox;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SearchVehiclesQuery(
    Gearbox gearbox,
    @FutureOrPresent
    LocalDateTime pickupDate,
    @FutureOrPresent
    LocalDateTime returnDate,
    @DecimalMin(value = "0.0")
    BigDecimal rentalPricePerDayFrom,
    @DecimalMin(value = "0.0")
    BigDecimal rentalPricePerDayTo,
    Category category,
    String orderBy,
    String order,
    @Min(1)
    Integer page,
    @Min(1) @Positive
    Integer pageSize
) {
    public SearchVehiclesQuery {
        orderBy = orderBy == null ? "" : orderBy;
        order = order == null ? "" : order;
        pageSize = pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}
