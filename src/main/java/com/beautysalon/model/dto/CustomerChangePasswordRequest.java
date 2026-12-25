package com.beautysalon.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 已登录顾客修改密码请求 */
@Data
public class CustomerChangePasswordRequest {

    @NotBlank(message = "当前密码不能为空")
    @Size(min = 6, max = 32, message = "当前密码长度需为 6-32 位")
    private String currentPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 32, message = "新密码长度需为 6-32 位")
    private String newPassword;
}
