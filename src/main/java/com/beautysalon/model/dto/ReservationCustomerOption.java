package com.beautysalon.model.dto;

import com.beautysalon.model.entity.Customer;
import lombok.Builder;
import lombok.Data;

/**
 * 代客创建预约的顾客候选项
 *
 * <p>仅返回选择顾客所需的基础字段；手机号作为代客创建请求的定位参数。</p>
 */
@Data
@Builder
public class ReservationCustomerOption {

    /** 顾客 id */
    private Long customerId;

    /** 手机号（登录账号） */
    private String phone;

    /** 姓名/昵称 */
    private String nickname;

    /** 状态：1启用 0禁用 */
    private Integer status;

    /** 实体 → 候选项 */
    public static ReservationCustomerOption of(Customer customer) {
        return ReservationCustomerOption.builder()
                .customerId(customer.getId())
                .phone(customer.getPhone())
                .nickname(customer.getNickname())
                .status(customer.getStatus())
                .build();
    }
}
