package com.example.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ai.DTO.response.KnowledgeCategoryTreeDTO;
import com.example.ai.entity.KnowledgeCategory;
import com.example.ai.mapper.KnowledgeCategoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeCategoryService {

    @Resource
    private KnowledgeCategoryMapper knowledgeCategoryMapper;

    /**
     * 查询知识分类树（全部启用分类，按 parent_id 组装树形结构）
     */
    public List<KnowledgeCategoryTreeDTO> getCategoryTree() {
        LambdaQueryWrapper<KnowledgeCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(KnowledgeCategory::getStatus, 1)
                .orderByAsc(KnowledgeCategory::getSortOrder)
                .orderByAsc(KnowledgeCategory::getId);
        List<KnowledgeCategory> categories = knowledgeCategoryMapper.selectList(queryWrapper);

        // 组装树形结构
        List<KnowledgeCategoryTreeDTO> treeNodes = categories.stream()
                .map(this::entityToTreeDTO)
                .collect(Collectors.toList());

        return buildTree(treeNodes);
    }

    private KnowledgeCategoryTreeDTO entityToTreeDTO(KnowledgeCategory category) {
        return KnowledgeCategoryTreeDTO.builder()
                .id(category.getId())
                .parentId(category.getParentId())
                .categoryName(category.getCategoryName())
                .categoryCode(category.getCategoryCode())
                .description(category.getDescription())
                .sortOrder(category.getSortOrder())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .children(new ArrayList<>())
                .build();
    }

    private List<KnowledgeCategoryTreeDTO> buildTree(List<KnowledgeCategoryTreeDTO> nodes) {
        List<KnowledgeCategoryTreeDTO> roots = new ArrayList<>();
        for (KnowledgeCategoryTreeDTO node : nodes) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
            } else {
                KnowledgeCategoryTreeDTO parent = findParent(nodes, node.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    // 父分类不存在（如已删除），作为顶级节点处理
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    private KnowledgeCategoryTreeDTO findParent(List<KnowledgeCategoryTreeDTO> nodes, Long parentId) {
        for (KnowledgeCategoryTreeDTO node : nodes) {
            if (node.getId().equals(parentId)) {
                return node;
            }
        }
        return null;
    }
}
