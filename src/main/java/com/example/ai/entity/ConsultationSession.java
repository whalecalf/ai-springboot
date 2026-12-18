package com.example.ai.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 心理咨询会话实体，对应表 consultation_session
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("consultation_session")
public class ConsultationSession implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 会话ID（主键，自增） */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户ID */
    @NotNull(message = "用户ID不能为空")
    @TableField("user_id")
    private Long userId;

    /** 会话标题 */
    @Size(max = 200, message = "会话标题长度不能超过200个字符")
    @TableField("session_title")
    private String sessionTitle;

    /** 会话状态：1-进行中 0-已结束 */
    @TableField("status")
    private Integer status;

    /** 会话累计消息数 */
    @TableField("message_count")
    private Integer messageCount;

    /** 开始时间 */
    @TableField("started_at")
    private LocalDateTime startedAt;

    /** 最后一条消息时间 */
    @TableField("last_message_at")
    private LocalDateTime lastMessageAt;

    /** 会话结束时间 */
    @TableField("ended_at")
    private LocalDateTime endedAt;

    /** 最后一次情绪分析结果（JSON格式） */
    @TableField("last_emotion_analysis")
    private String lastEmotionAnalysis;

    /** 最后一次情绪分析更新时间 */
    @TableField("last_emotion_updated_at")
    private LocalDateTime lastEmotionUpdatedAt;

    /** 创建时间 */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 会话是否进行中
     */
    public boolean isActive() {
        return Integer.valueOf(1).equals(this.status);
    }
}
