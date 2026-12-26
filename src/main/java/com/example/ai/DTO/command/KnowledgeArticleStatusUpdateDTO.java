package com.example.ai.DTO.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 知识文章状态修改参数
 */
@Data
public class KnowledgeArticleStatusUpdateDTO {
    /** 状态 1:已发布 */
    @NotNull(message = "文章状态不能为空")
    private Integer status;
}
