package com.example.ai.controller;

import com.example.ai.DTO.command.KnowledgeArticlePageQueryDTO;
import com.example.ai.DTO.response.KnowledgeArticlePageDTO;
import com.example.ai.DTO.response.KnowledgeCategoryTreeDTO;
import com.example.ai.DTO.response.PageResultDTO;
import com.example.ai.common.Result;
import com.example.ai.service.KnowledgeArticleService;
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

    @Resource
    private KnowledgeArticleService knowledgeArticleService;

    // 获取知识分类树
    @GetMapping("/category/tree")
    public Result<List<KnowledgeCategoryTreeDTO>> getCategoryTree() {
        List<KnowledgeCategoryTreeDTO> tree = knowledgeCategoryService.getCategoryTree();
        return Result.ok(tree);
    }

    // 分页获取知识文章列表
    @GetMapping("/article/page")
    public Result<PageResultDTO<KnowledgeArticlePageDTO>> getArticlePage(KnowledgeArticlePageQueryDTO query) {
        PageResultDTO<KnowledgeArticlePageDTO> result = knowledgeArticleService.page(query);
        return Result.ok(result);
    }
}
