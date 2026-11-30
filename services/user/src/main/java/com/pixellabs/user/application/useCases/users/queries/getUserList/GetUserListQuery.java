package com.pixellabs.user.application.useCases.users.queries.getUserList;

import jakarta.validation.constraints.Min;

public record GetUserListQuery(
    String orderBy,
    String order,
    @Min(1)
    Integer page,
    Integer pageSize
) {
    public GetUserListQuery {
        orderBy = orderBy == null ? "" : orderBy;
        order = order == null ? "" : order;
        pageSize = pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}