package com.beautysalon.service.impl;

import com.beautysalon.common.LoginContext;
import com.beautysalon.mapper.DashboardMapper;
import com.beautysalon.model.dto.TodayOverviewResponse;
import com.beautysalon.service.DashboardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 今日概览聚合实现。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;
    private final LoginContext loginContext;
    private final ZoneId zoneId;

    public DashboardServiceImpl(DashboardMapper dashboardMapper,
                                LoginContext loginContext,
                                @Value("${app.timezone:Asia/Shanghai}") String timezone) {
        this.dashboardMapper = dashboardMapper;
        this.loginContext = loginContext;
        this.zoneId = ZoneId.of(timezone);
    }

    @Override
    public TodayOverviewResponse today() {
        long merchantId = loginContext.merchantId();
        LocalDate today = LocalDate.now(zoneId);
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        TodayOverviewResponse response = dashboardMapper.selectTodayOverview(
                merchantId, start, end);
        if (response == null) {
            response = new TodayOverviewResponse();
        }
        response.setDate(today);
        return response;
    }
}
