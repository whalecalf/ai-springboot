package com.example.ai.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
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
 * 知识文章分类实体，对应表 knowledge_category
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("knowledge_category")
public class KnowledgeCategory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 分类ID（主键，自增） */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 父分类ID（0 表示顶级分类） */
    @TableField("parent_id")
    private Long parentId;

    /** 分类名称 */
    @TableField("category_name")
    private String categoryName;

    /** 分类代码（唯一） */
    @TableField("category_code")
    private String categoryCode;

    /** 分类描述 */
    @TableField("description")
    private String description;

    /** 排序 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 状态 0:禁用 1:启用 */
    @TableField("status")
    private Integer status;

    /** 创建时间 */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
