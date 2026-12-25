package com.beautysalon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.beautysalon.model.dto.AuditLogAdminResponse;
import com.beautysalon.model.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 审计日志 Mapper（数据访问层）
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {

    /**
     * 分页查询指定商户审计日志。
     */
    @Select("""
            <script>
            SELECT
              id,
              actor_id,
              action,
              target_type,
              target_id,
              detail,
              created_at
            FROM audit_log
            WHERE merchant_id = #{merchantId}
            <if test="action != null">
              AND action = #{action}
            </if>
            <if test="actorId != null">
              AND actor_id = #{actorId}
            </if>
            <if test="targetType != null">
              AND target_type = #{targetType}
            </if>
            <if test="targetId != null">
              AND target_id = #{targetId}
            </if>
            <if test="startDate != null">
              AND created_at &gt;= #{startDate}
            </if>
            <if test="endDate != null">
              AND created_at &lt; DATE_ADD(#{endDate}, INTERVAL 1 DAY)
            </if>
            ORDER BY created_at DESC, id DESC
            </script>
            """)
    IPage<AuditLogAdminResponse> selectAdminPage(
            Page<AuditLogAdminResponse> page,
            @Param("merchantId") Long merchantId,
            @Param("action") String action,
            @Param("actorId") Long actorId,
            @Param("targetType") String targetType,
            @Param("targetId") Long targetId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
