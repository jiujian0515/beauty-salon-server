package com.beautysalon.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.common.PageResult;
import com.beautysalon.common.Result;
import com.beautysalon.model.dto.AuditLogAdminResponse;
import com.beautysalon.service.AuditLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 商户端审计日志查询接口（仅管理员，只读）。
 */
@RestController
@RequestMapping("/api/v1/admin/audit-logs")
@SaCheckRole("ADMIN")
public class AuditLogController {

    private static final int MAX_PAGE_SIZE = 100;

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /**
     * 分页查询当前商户审计日志，可按操作、操作人、目标及日期范围筛选。
     */
    @GetMapping
    public Result<PageResult<AuditLogAdminResponse>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) Long targetId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (page < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "页码必须大于等于 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "每页条数必须在 1 到 " + MAX_PAGE_SIZE + " 之间");
        }
        if (actorId != null && actorId < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "操作人 id 必须大于等于 1");
        }
        if (targetId != null && targetId < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "目标 id 必须大于等于 1");
        }
        return Result.ok(auditLogService.adminPage(
                page, size, action, actorId, targetType, targetId, startDate, endDate));
    }
}
