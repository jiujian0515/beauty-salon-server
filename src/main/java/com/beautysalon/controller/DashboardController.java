package com.beautysalon.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.beautysalon.common.Result;
import com.beautysalon.model.dto.TodayOverviewResponse;
import com.beautysalon.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户端今日概览仪表盘。
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@SaCheckRole(value = {"ADMIN", "STAFF"}, mode = SaMode.OR)
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * 今日概览。
     *
     * <p>同时提供 /today、/overview 和根路径，便于后台页面使用统一仪表盘入口。</p>
     */
    @GetMapping({"", "/today", "/overview", "/today-overview"})
    public Result<TodayOverviewResponse> today() {
        return Result.ok(dashboardService.today());
    }
}
