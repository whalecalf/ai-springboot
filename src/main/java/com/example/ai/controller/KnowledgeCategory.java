package com.example.ai.controller;

import com.example.ai.DTO.response.KnowledgeCategoryTreeDTO;
import com.example.ai.common.Result;
import com.example.ai.service.KnowledgeCategoryService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeCategory {

    @Resource
    private KnowledgeCategoryService knowledgeCategoryService;

    // 获取知识分类树
    @GetMapping("/category/tree")
    public Result<List<KnowledgeCategoryTreeDTO>> getCategoryTree() {
        List<KnowledgeCategoryTreeDTO> tree = knowledgeCategoryService.getCategoryTree();
        return Result.ok(tree);
    }
}
