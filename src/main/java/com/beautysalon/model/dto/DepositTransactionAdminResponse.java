package com.beautysalon.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户端定金流水列表 / 详情项
 */
@Data
public class DepositTransactionAdminResponse {

    private Long transactionId;
    private Long reservationId;
    private String orderNo;
    private String outTradeNo;
    private String channel;
    private Long amountCents;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paidAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String reservationNo;
    private String reservationStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appointmentTime;

    private Long customerId;
    private String customerNickname;
    private String customerPhone;
    private String serviceItemName;
}
