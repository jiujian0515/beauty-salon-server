package com.beautysalon.model.dto;

import com.beautysalon.model.entity.ServiceItem;
import lombok.Builder;
import lombok.Data;

/**
 * 代客创建预约的服务项目候选项
 *
 * <p>仅包含当前商户上架项目的预约展示字段。</p>
 */
@Data
@Builder
public class ReservationServiceItemOption {

    /** 服务项目 id */
    private Long serviceItemId;

    /** 服务名称 */
    private String name;

    /** 服务分类 */
    private String category;

    /** 服务时长（分钟） */
    private Integer durationMinutes;

    /** 价格（分） */
    private Long priceCents;

    /** 定金（分） */
    private Long depositCents;

    /** 实体 → 候选项 */
    public static ReservationServiceItemOption of(ServiceItem item) {
        return ReservationServiceItemOption.builder()
                .serviceItemId(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .durationMinutes(item.getDurationMinutes())
                .priceCents(item.getPriceCents())
                .depositCents(item.getDepositCents())
                .build();
    }
}
