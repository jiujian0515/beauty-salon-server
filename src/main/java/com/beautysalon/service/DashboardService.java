package com.beautysalon.service;

import com.beautysalon.model.dto.TodayOverviewResponse;

/**
 * 商户端仪表盘服务。
 */
public interface DashboardService {

    /** 获取当前商户的今日概览。 */
    TodayOverviewResponse today();
}
