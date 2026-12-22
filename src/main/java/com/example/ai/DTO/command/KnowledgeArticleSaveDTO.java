package com.example.ai.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 知识文章新增/编辑参数
 * id 为空表示新增，非空表示编辑
 */
@Data
public class KnowledgeArticleSaveDTO {
    /** 文章标题 */
    @NotBlank(message = "文章标题不能为空")
    private String title;

    /** 文章内容 */
    @NotBlank(message = "文章内容不能为空")
    private String content;

    /** 封面图片 */
    @NotBlank(message = "封面图片不能为空")
    private String coverImage;

    /** 所属分类 */
    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    /** 文章摘要 */
    @NotBlank(message = "文章摘要不能为空")
    private String summary;

    /** 标签 */
    @NotBlank(message = "标签不能为空")
    private String tags;

    /** 文章ID（编辑时必填，新增时为空） */
    private String id;
}
