package com.example.ai.DTO.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识文章详情 DTO
 */
@Data
@Builder
public class KnowledgeArticleDetailDTO {
    /** 文章ID */
    private String id;
    /** 分类ID */
    private Long categoryId;
    /** 分类名称 */
    private String categoryName;
    /** 文章标题 */
    private String title;
    /** 文章摘要 */
    private String summary;
    /** 文章内容 */
    private String content;
    /** 封面图片 */
    private String coverImage;
    /** 标签 */
    private String tags;
    /** 作者ID */
    private Long authorId;
    /** 作者名称 */
    private String authorName;
    /** 阅读次数 */
    private Integer readCount;
    /** 状态 */
    private Integer status;
    /** 发布时间 */
    private LocalDateTime publishedAt;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
}
