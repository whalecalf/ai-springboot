package com.example.ai.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 知识文章编辑参数
 * 文章标题、所属分类、文章内容为必填，其余字段均为可选；未传（为 null）的字段保持原值不变
 */
@Data
public class KnowledgeArticleUpdateDTO {
    /** 文章标题 */
    @NotBlank(message = "文章标题不能为空")
    private String title;

    /** 文章内容 */
    @NotBlank(message = "文章内容不能为空")
    private String content;

    /** 所属分类 */
    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    /** 封面图片（可选） */
    private String coverImage;

    /** 文章摘要（可选） */
    private String summary;

    /** 标签（可选） */
    private String tags;
}
