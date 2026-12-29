package com.letstravel.admin.client;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "TRAVEL-SERVICE", url = "http://TRAVEL-SERVICE:8082")
public interface TravelClient {
    @GetMapping("/api/travel/dashboard/general")
    GlobalTravelsData getGlobalTravelsData();

    @GetMapping("/api/travel/dashboard/managers")
    List<ManagersTravelData> getTravelManagersData(@RequestParam("ids") List<UUID> ids);
    
    public record ManagersTravelData(
        UUID managerId,
        Integer ManagerTravels,
        BigDecimal ManagerIncome
    ) {}

    public record GlobalTravelsData(
        Integer NumberOfOrginizedTravels,
        BigDecimal TotalIncome,
        Integer UpcomingDeparturs,
        List<MonthlyIncoms> monthlyIncoms
    ) {
    }

    public record MonthlyIncoms(
        Integer year,
        Integer month,
        BigDecimal income
    ) {
    }
}
