package com.beautysalon.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

/**
 * 商户端今日概览仪表盘数据。
 */
@Data
public class TodayOverviewResponse {

    /** 概览日期（Asia/Shanghai） */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    /** 今日预约单总数 */
    private long reservationCount;

    /** 今日待支付预约数 */
    private long pendingPaymentCount;

    /** 今日待服务预约数（已确认） */
    private long pendingServiceCount;

    /** 今日已完成预约数 */
    private long completedCount;

    /** 今日取消预约数 */
    private long cancelledCount;

    /** 今日已退款预约数 */
    private long refundedCount;

    /** 今日已确认定金收入（单位：分） */
    private long revenueCents;

    /** 今日可售时段数量 */
    private long sellableSlotCount;

    /** 今日已占用时段数量 */
    private long occupiedSlotCount;

    /** 今日锁定时段数量 */
    private long lockedSlotCount;
}
