package com.example.library.application.service;

import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.port.query.DashboardQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardApplicationService {

    private final DashboardQueryPort dashboardQueryPort;

    public DashboardStatsView stats() {
        return dashboardQueryPort.stats();
    }
}
