package com.letstravel.admin.serivce.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.letstravel.admin.client.*;
import com.letstravel.admin.client.TravelClient.*;
import com.letstravel.admin.client.UserClient.Managers;

import com.letstravel.admin.dtos.*;
import com.letstravel.admin.serivce.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserClient userClient;
    private final TravelClient travelClient;

    @Override
    public DashboardResponse getDashboardMetrics() {
        final List<Managers> managers = userClient.getAllManagers();
        final Integer numberOfManagers = managers.size();
        final Integer activeManagers = (int) managers.stream()
            .filter(m -> m.status() == "ACTIVE")
            .count();
        final GlobalTravelsData globalData = travelClient.getGlobalTravelsData();
        final List<UUID> managerIds = managers.stream()
            .map(m -> m.id())
            .toList();
        final List<ManagersTravelData> managersTraveldata = travelClient.getTravelManagersData(managerIds); 
        final Map<UUID, ManagersTravelData> mapping = managersTraveldata.stream()
            .collect(Collectors.toMap(
                ManagersTravelData::managerId, 
                Function.identity()
            ));
        final List<ManagersData> topManagers = managers.stream().map(manager -> {
            ManagersTravelData data = mapping.get(manager.id());
            return new ManagersData(
                manager.id(),
                manager.firstName(),
                manager.lastName(),
                manager.avatarUrl(),
                manager.status(),
                data != null ? data.ManagerTravels() : 0L,
                data != null ? data.ManagerIncome() : BigDecimal.ZERO
            );
        }).sorted(Comparator.comparing(
            ManagersData::totalIncome,
            Comparator.reverseOrder()
        )).limit(10)
        .toList();
        
        final DashboardResponse dashboardResponse = new DashboardResponse(
            numberOfManagers, 
            activeManagers, 
            globalData.NumberOfOrginizedTravels(), 
            globalData.UpcomingDeparturs(), 
            globalData.TotalIncome(), 
            globalData.monthlyIncoms(),
            topManagers
        );

        return dashboardResponse;
    }
    
}
