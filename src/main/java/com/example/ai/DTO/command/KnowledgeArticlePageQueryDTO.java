package com.example.ai.DTO.command;

import lombok.Data;

/**
 * 知识文章分页查询参数
 */
@Data
public class KnowledgeArticlePageQueryDTO {
    /** 文章标题（模糊查询） */
    private String title;

    /** 分类ID */
    private String categoryId;

    /** 状态 */
    private String status;

    /** 作者名称（模糊查询） */
    private String authorName;

    /** 当前页 */
    private String currentPage;

    /** 分页数 */
    private String size;
}
