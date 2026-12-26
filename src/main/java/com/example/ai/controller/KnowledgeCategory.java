package com.example.ai.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.ai.DTO.command.KnowledgeArticlePageQueryDTO;
import com.example.ai.DTO.command.KnowledgeArticleSaveDTO;
import com.example.ai.DTO.command.KnowledgeArticleStatusUpdateDTO;
import com.example.ai.DTO.command.KnowledgeArticleUpdateDTO;
import com.example.ai.DTO.response.KnowledgeArticleDetailDTO;
import com.example.ai.DTO.response.KnowledgeArticlePageDTO;
import com.example.ai.DTO.response.KnowledgeCategoryTreeDTO;
import com.example.ai.DTO.response.PageResultDTO;
import com.example.ai.common.Result;
import com.example.ai.service.KnowledgeArticleService;
import com.example.ai.service.KnowledgeCategoryService;
import com.example.ai.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    // 查询文章详情
    @GetMapping("/article/{id}")
    public Result<KnowledgeArticleDetailDTO> getArticleDetail(@PathVariable("id") String id) {
        KnowledgeArticleDetailDTO detail = knowledgeArticleService.detail(id);
        return Result.ok(detail);
    }

    // 编辑文章（id 为路径参数）
    @PutMapping("/article/{id}")
    public Result<String> updateArticle(@PathVariable("id") String id,
                                        @Valid @RequestBody KnowledgeArticleUpdateDTO updateDTO) {
        String articleId = knowledgeArticleService.update(id, updateDTO);
        return Result.ok(articleId);
    }

    // 修改文章状态（id 为路径参数）
    @PutMapping("/article/{id}/status")
    public Result<String> updateArticleStatus(@PathVariable("id") String id,
                                              @Valid @RequestBody KnowledgeArticleStatusUpdateDTO statusDTO) {
        String articleId = knowledgeArticleService.updateStatus(id, statusDTO);
        return Result.ok(articleId);
    }

    // 删除文章（id 为路径参数）
    @DeleteMapping("/article/{id}")
    public Result<String> deleteArticle(@PathVariable("id") String id) {
        String articleId = knowledgeArticleService.delete(id);
        return Result.ok(articleId);
    }

    // 文章新增/编辑（id 为空新增，非空编辑）
    @PostMapping("/article")
    public Result<String> saveArticle(@Valid @RequestBody KnowledgeArticleSaveDTO saveDTO) {
        // 从 token 中解析出当前用户 id，作为文章作者
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long authorId = jwt.getClaim("userId").asLong();

        String id = knowledgeArticleService.save(saveDTO, authorId);
        return Result.ok(id);
    }
}
