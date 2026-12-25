package com.beautysalon.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.common.PageResult;
import com.beautysalon.common.Result;
import com.beautysalon.model.dto.DepositTransactionAdminResponse;
import com.beautysalon.service.DepositTransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 商户端定金流水查询接口（仅管理员）
 */
@RestController
@RequestMapping("/api/v1/admin/deposit-transactions")
@SaCheckRole("ADMIN")
public class AdminDepositTransactionController {

    private static final int MAX_PAGE_SIZE = 100;

    private final DepositTransactionService depositTransactionService;

    public AdminDepositTransactionController(DepositTransactionService depositTransactionService) {
        this.depositTransactionService = depositTransactionService;
    }

    /**
     * 查询本商户定金流水，支持流水状态、订单相关信息和创建日期筛选。
     */
    @GetMapping
    public Result<PageResult<DepositTransactionAdminResponse>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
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
        return Result.ok(depositTransactionService.adminPage(
                page, size, status, keyword, startDate, endDate));
    }

    /**
     * 查询本商户单条流水详情。
     */
    @GetMapping("/{id}")
    public Result<DepositTransactionAdminResponse> detail(@PathVariable Long id) {
        if (id == null || id < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "流水 id 必须大于等于 1");
        }
        return Result.ok(depositTransactionService.adminDetail(id));
    }
}
