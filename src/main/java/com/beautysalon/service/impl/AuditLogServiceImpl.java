package com.beautysalon.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.common.LoginContext;
import com.beautysalon.common.PageResult;
import com.beautysalon.mapper.AuditLogMapper;
import com.beautysalon.model.dto.AuditLogAdminResponse;
import com.beautysalon.service.AuditLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Locale;

/**
 * 商户端审计日志查询实现。
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper auditLogMapper;
    private final LoginContext loginContext;

    public AuditLogServiceImpl(AuditLogMapper auditLogMapper, LoginContext loginContext) {
        this.auditLogMapper = auditLogMapper;
        this.loginContext = loginContext;
    }

    @Override
    public PageResult<AuditLogAdminResponse> adminPage(
            int page, int size, String action, Long actorId, String targetType,
            Long targetId, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "开始日期不能晚于结束日期");
        }

        String normalizedAction = normalize(action);
        String normalizedTargetType = normalize(targetType);
        IPage<AuditLogAdminResponse> result = auditLogMapper.selectAdminPage(
                new Page<>(page, size), loginContext.merchantId(), normalizedAction,
                actorId, normalizedTargetType, targetId, startDate, endDate);
        return PageResult.of(result, result.getRecords());
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : null;
    }
}
