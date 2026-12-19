package com.example.ai.DTO.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识分类树节点 DTO
 */
@Data
@Builder
public class KnowledgeCategoryTreeDTO {
    /** 分类ID */
    private Long id;
    /** 父分类ID */
    private Long parentId;
    /** 分类名称 */
    private String categoryName;
    /** 分类代码 */
    private String categoryCode;
    /** 分类描述 */
    private String description;
    /** 排序 */
    private Integer sortOrder;
    /** 状态 0:禁用 1:启用 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
    /** 子分类 */
    private List<KnowledgeCategoryTreeDTO> children;
}
