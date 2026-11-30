package com.pixellabs.inventory.application.useCases.vehicles.queries.getVehicleList;

import com.pixellabs.inventory.domain.variantAggregate.Gearbox;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record GetVehicleListQuery(
    Gearbox gearbox,
    @Min(1950) Integer yearOfProduction,
    Integer power,
    Integer engineSize,
    @FutureOrPresent
    LocalDateTime pickupDate,
    @FutureOrPresent
    LocalDateTime returnDate,
    @DecimalMin(value = "0.0")
    BigDecimal rentalPricePerDayFrom,
    @DecimalMin(value = "0.0")
    BigDecimal rentalPricePerDayTo,
    UUID modelId,

    String orderBy,
    String order,
    @Min(1)
    Integer page,
    @Min(1) @Positive
    Integer pageSize
) {
    public GetVehicleListQuery {
        orderBy = orderBy == null ? "" : orderBy;
        order = order == null ? "" : order;
        pageSize = pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}