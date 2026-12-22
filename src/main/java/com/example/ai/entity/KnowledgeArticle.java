package com.example.ai.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 知识文章实体，对应表 knowledge_article
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("knowledge_article")
public class KnowledgeArticle implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 文章ID（UUID） */
    @TableId("id")
    private String id;

    /** 分类ID */
    @TableField("category_id")
    private Long categoryId;

    /** 文章标题 */
    @TableField("title")
    private String title;

    /** 文章摘要 */
    @TableField("summary")
    private String summary;

    /** 文章内容 */
    @TableField("content")
    private String content;

    /** 封面图片 */
    @TableField("cover_image")
    private String coverImage;

    /** 标签 */
    @TableField("tags")
    private String tags;

    /** 作者ID */
    @TableField("author_id")
    private Long authorId;

    /** 阅读次数 */
    @TableField("read_count")
    private Integer readCount;

    /** 状态 1:已发布 */
    @TableField("status")
    private Integer status;

    /** 发布时间 */
    @TableField("published_at")
    private LocalDateTime publishedAt;

    /** 创建时间 */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
