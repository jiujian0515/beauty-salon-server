package com.beautysalon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.beautysalon.model.dto.DepositTransactionAdminResponse;
import com.beautysalon.model.entity.DepositTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;

/**
 * 定金流水 Mapper（数据访问层）
 */
@Mapper
public interface DepositTransactionMapper extends BaseMapper<DepositTransaction> {

    /**
     * 分页查询本商户定金流水及关联预约信息。
     */
    @Select("""
            <script>
            SELECT
              dt.id AS transaction_id,
              dt.reservation_id,
              dt.order_no,
              dt.out_trade_no,
              dt.channel,
              dt.amount_cents,
              dt.status,
              dt.paid_at,
              dt.refunded_at,
              dt.created_at,
              r.reservation_no,
              r.status AS reservation_status,
              r.appointment_time,
              c.id AS customer_id,
              c.nickname AS customer_nickname,
              c.phone AS customer_phone,
              si.name AS service_item_name
            FROM deposit_transaction dt
            LEFT JOIN reservation r
              ON r.id = dt.reservation_id AND r.merchant_id = dt.merchant_id
            LEFT JOIN customer c ON c.id = r.customer_id
            LEFT JOIN service_item si
              ON si.id = r.service_item_id AND si.merchant_id = dt.merchant_id
            WHERE dt.merchant_id = #{merchantId}
            <if test="status != null">
              AND dt.status = #{status}
            </if>
            <if test="keyword != null">
              AND (
                dt.order_no LIKE CONCAT('%', #{keyword}, '%')
                OR dt.out_trade_no LIKE CONCAT('%', #{keyword}, '%')
                OR r.reservation_no LIKE CONCAT('%', #{keyword}, '%')
                OR c.phone LIKE CONCAT('%', #{keyword}, '%')
                OR c.nickname LIKE CONCAT('%', #{keyword}, '%')
              )
            </if>
            <if test="startDate != null">
              AND dt.created_at &gt;= #{startDate}
            </if>
            <if test="endDate != null">
              AND dt.created_at &lt; DATE_ADD(#{endDate}, INTERVAL 1 DAY)
            </if>
            ORDER BY dt.created_at DESC, dt.id DESC
            </script>
            """)
    IPage<DepositTransactionAdminResponse> selectAdminPage(
            Page<DepositTransactionAdminResponse> page,
            @Param("merchantId") Long merchantId,
            @Param("status") String status,
            @Param("keyword") String keyword,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 按流水 id 查询本商户流水详情。
     */
    @Select("""
            SELECT
              dt.id AS transaction_id,
              dt.reservation_id,
              dt.order_no,
              dt.out_trade_no,
              dt.channel,
              dt.amount_cents,
              dt.status,
              dt.paid_at,
              dt.refunded_at,
              dt.created_at,
              r.reservation_no,
              r.status AS reservation_status,
              r.appointment_time,
              c.id AS customer_id,
              c.nickname AS customer_nickname,
              c.phone AS customer_phone,
              si.name AS service_item_name
            FROM deposit_transaction dt
            LEFT JOIN reservation r
              ON r.id = dt.reservation_id AND r.merchant_id = dt.merchant_id
            LEFT JOIN customer c ON c.id = r.customer_id
            LEFT JOIN service_item si
              ON si.id = r.service_item_id AND si.merchant_id = dt.merchant_id
            WHERE dt.id = #{id} AND dt.merchant_id = #{merchantId}
            LIMIT 1
            """)
    DepositTransactionAdminResponse selectAdminDetail(@Param("id") Long id,
                                                       @Param("merchantId") Long merchantId);

    /** 按平台交易号查询（支付回调幂等键） */
    @Select("SELECT * FROM deposit_transaction WHERE out_trade_no = #{outTradeNo} LIMIT 1")
    DepositTransaction selectByOutTradeNo(@Param("outTradeNo") String outTradeNo);

    /**
     * 原子置为支付成功：只有 PENDING 才能流转，重复回调影响行数为 0。
     */
    @Update("""
            UPDATE deposit_transaction
            SET status = 'SUCCESS', paid_at = NOW()
            WHERE out_trade_no = #{outTradeNo} AND status = 'PENDING'
            """)
    int markSuccess(@Param("outTradeNo") String outTradeNo);

    /** 按预约单查询定金流水（一次预约最多一条） */
    @Select("SELECT * FROM deposit_transaction WHERE reservation_id = #{reservationId} LIMIT 1")
    DepositTransaction selectByReservationId(@Param("reservationId") Long reservationId);

    /** 退款成功：SUCCESS → REFUNDED，同时记录退款时间 */
    @Update("""
            UPDATE deposit_transaction
            SET status = 'REFUNDED', refunded_at = NOW()
            WHERE reservation_id = #{reservationId} AND status = 'SUCCESS'
            """)
    int markRefunded(@Param("reservationId") Long reservationId);

    /** 未支付订单取消：PENDING → EXPIRED */
    @Update("""
            UPDATE deposit_transaction
            SET status = 'EXPIRED'
            WHERE reservation_id = #{reservationId} AND status = 'PENDING'
            """)
    int markExpired(@Param("reservationId") Long reservationId);
}
