package com.letstravel.admin.dtos;

import java.math.BigDecimal;
import java.util.List;
import com.letstravel.admin.client.TravelClient.*;

public record DashboardResponse(
    Integer TotalManagers,
    Integer ActiveManagers,
    Integer OrganaziedTravels,
    Integer UpcommingTravels,
    BigDecimal TotalIncome,
    List<MonthlyIncoms> monthlyIncoms,
    List<ManagersData> topManagers
) {
}

