package com.beautysalon.service;

import com.beautysalon.common.PageResult;
import com.beautysalon.model.dto.DepositTransactionAdminResponse;

import java.time.LocalDate;

/**
 * 商户端定金流水查询服务
 */
public interface DepositTransactionService {

    PageResult<DepositTransactionAdminResponse> adminPage(
            int page, int size, String status, String keyword,
            LocalDate startDate, LocalDate endDate);

    DepositTransactionAdminResponse adminDetail(Long id);
}
