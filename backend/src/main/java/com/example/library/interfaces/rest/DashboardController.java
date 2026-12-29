package com.example.library.interfaces.rest;

import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.service.DashboardApplicationService;
import com.example.library.interfaces.rest.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardApplicationService dashboardService;

    @GetMapping("/stats")
    public ApiResponse<DashboardStatsView> stats() {
        return ApiResponse.ok(dashboardService.stats());
    }
}
