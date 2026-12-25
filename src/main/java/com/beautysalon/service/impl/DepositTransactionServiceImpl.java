package com.beautysalon.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.common.LoginContext;
import com.beautysalon.common.PageResult;
import com.beautysalon.mapper.DepositTransactionMapper;
import com.beautysalon.model.dto.DepositTransactionAdminResponse;
import com.beautysalon.service.DepositTransactionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;

/**
 * 商户端定金流水查询实现
 */
@Service
public class DepositTransactionServiceImpl implements DepositTransactionService {

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PENDING", "SUCCESS", "FAILED", "EXPIRED", "REFUNDED");

    private final DepositTransactionMapper depositTransactionMapper;
    private final LoginContext loginContext;

    public DepositTransactionServiceImpl(DepositTransactionMapper depositTransactionMapper,
                                          LoginContext loginContext) {
        this.depositTransactionMapper = depositTransactionMapper;
        this.loginContext = loginContext;
    }

    @Override
    public PageResult<DepositTransactionAdminResponse> adminPage(
            int page, int size, String status, String keyword,
            LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "开始日期不能晚于结束日期");
        }

        String normalizedStatus = null;
        if (StringUtils.hasText(status)) {
            normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "定金流水状态不合法");
            }
        }

        IPage<DepositTransactionAdminResponse> result =
                depositTransactionMapper.selectAdminPage(
                        new Page<>(page, size), loginContext.merchantId(), normalizedStatus,
                        StringUtils.hasText(keyword) ? keyword.trim() : null,
                        startDate, endDate);
        return PageResult.of(result, result.getRecords());
    }

    @Override
    public DepositTransactionAdminResponse adminDetail(Long id) {
        DepositTransactionAdminResponse transaction =
                depositTransactionMapper.selectAdminDetail(id, loginContext.merchantId());
        if (transaction == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "定金流水不存在");
        }
        return transaction;
    }
}
