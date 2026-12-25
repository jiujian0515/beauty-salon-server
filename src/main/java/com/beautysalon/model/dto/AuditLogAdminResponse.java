package com.beautysalon.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户端审计日志列表项。
 */
@Data
public class AuditLogAdminResponse {

    private Long id;
    private Long actorId;
    private String action;
    private String targetType;
    private Long targetId;
    private String detail;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
