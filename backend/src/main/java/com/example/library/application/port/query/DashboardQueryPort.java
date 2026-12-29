package com.example.library.application.port.query;

import com.example.library.application.dto.view.DashboardStatsView;

/**
 * 读侧端口：工作台统计聚合。
 */
public interface DashboardQueryPort {

    DashboardStatsView stats();
}
