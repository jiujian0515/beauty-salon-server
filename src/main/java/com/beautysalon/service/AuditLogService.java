package com.beautysalon.service;

import com.beautysalon.common.PageResult;
import com.beautysalon.model.dto.AuditLogAdminResponse;

import java.time.LocalDate;

/**
 * 商户端审计日志查询服务。
 */
public interface AuditLogService {

    PageResult<AuditLogAdminResponse> adminPage(
            int page, int size, String action, Long actorId, String targetType,
            Long targetId, LocalDate startDate, LocalDate endDate);
}
