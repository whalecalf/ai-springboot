package com.example.ai.DTO.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 咨询会话分页列表项 DTO
 */
@Data
@Builder
public class ConsultationSessionPageDTO {

    /** 会话ID */
    private Long id;

    /** 所属用户ID */
    private Long userId;

    /** 所属用户昵称（无昵称时回退为用户名） */
    private String userNickname;

    /** 会话标题 */
    private String sessionTitle;

    /** 会话状态：1-进行中 0-已结束 */
    private Integer status;

    /** 会话累计消息数 */
    private Integer messageCount;

    /** 开始时间 */
    private LocalDateTime startedAt;

    /** 最后一条消息时间 */
    private LocalDateTime lastMessageAt;

    /** 会话结束时间 */
    private LocalDateTime endedAt;

    /** 最后一次情绪分析结果（JSON格式） */
    private String lastEmotionAnalysis;

    /** 最后一次情绪分析更新时间 */
    private LocalDateTime lastEmotionUpdatedAt;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
