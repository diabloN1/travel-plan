package com.letstravel.admin.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ManagersData(
    UUID id,
    String firstName,
    String lastName,
    String avatarUrl,
    String status,
    Long organizedTravels,
    BigDecimal totalIncome
) {
}
