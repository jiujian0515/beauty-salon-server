package com.beautysalon.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 后台代客创建预约请求
 */
@Data
public class ReservationAdminCreateRequest {

    /** 顾客手机号 */
    @NotBlank(message = "顾客手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String customerPhone;

    /** 服务项目 id */
    @NotNull(message = "服务项目不能为空")
    private Long serviceItemId;

    /** 时段库存 id */
    @NotNull(message = "预约时段不能为空")
    private Long slotId;

    /** 是否疗程预约 */
    private Boolean isCourse;
}
