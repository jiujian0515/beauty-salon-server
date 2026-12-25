package com.beautysalon.mapper;

import com.beautysalon.model.dto.TodayOverviewResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 仪表盘只读聚合查询。
 */
@Mapper
public interface DashboardMapper {

    @Select("""
            SELECT
              COUNT(r.id) AS reservationCount,
              COUNT(CASE WHEN r.status = 'PENDING_PAYMENT' THEN 1 END) AS pendingPaymentCount,
              COUNT(CASE WHEN r.status = 'CONFIRMED' THEN 1 END) AS pendingServiceCount,
              COUNT(CASE WHEN r.status = 'COMPLETED' THEN 1 END) AS completedCount,
              COUNT(CASE WHEN r.status = 'CANCELLED' THEN 1 END) AS cancelledCount,
              COUNT(CASE WHEN r.status = 'REFUNDED' THEN 1 END) AS refundedCount,
              COALESCE(SUM(CASE WHEN r.status IN ('CONFIRMED', 'COMPLETED')
                                THEN r.deposit_cents ELSE 0 END), 0) AS revenueCents,
              (
                SELECT COUNT(*)
                FROM slot_inventory s
                WHERE s.merchant_id = #{merchantId}
                  AND s.slot_date >= DATE(#{start})
                  AND s.slot_date < DATE(#{end})
                  AND s.status = 1
                  AND s.used < s.total
              ) AS sellableSlotCount,
              (
                SELECT COUNT(*)
                FROM slot_inventory s
                WHERE s.merchant_id = #{merchantId}
                  AND s.slot_date >= DATE(#{start})
                  AND s.slot_date < DATE(#{end})
                  AND s.status = 1
                  AND s.used > 0
              ) AS occupiedSlotCount,
              (
                SELECT COUNT(*)
                FROM slot_inventory s
                WHERE s.merchant_id = #{merchantId}
                  AND s.slot_date >= DATE(#{start})
                  AND s.slot_date < DATE(#{end})
                  AND s.status = 0
              ) AS lockedSlotCount
            FROM reservation r
            WHERE r.merchant_id = #{merchantId}
              AND r.appointment_time >= #{start}
              AND r.appointment_time < #{end}
            """)
    TodayOverviewResponse selectTodayOverview(@Param("merchantId") Long merchantId,
                                               @Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);
}
