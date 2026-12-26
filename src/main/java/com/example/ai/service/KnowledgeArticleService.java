package com.example.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ai.DTO.command.KnowledgeArticlePageQueryDTO;
import com.example.ai.DTO.command.KnowledgeArticleSaveDTO;
import com.example.ai.DTO.command.KnowledgeArticleStatusUpdateDTO;
import com.example.ai.DTO.command.KnowledgeArticleUpdateDTO;
import com.example.ai.DTO.response.KnowledgeArticleDetailDTO;
import com.example.ai.DTO.response.KnowledgeArticlePageDTO;
import com.example.ai.DTO.response.PageResultDTO;
import com.example.ai.entity.KnowledgeArticle;
import com.example.ai.entity.KnowledgeCategory;
import com.example.ai.entity.User;
import com.example.ai.exception.BusinessException;
import com.example.ai.mapper.KnowledgeArticleMapper;
import com.example.ai.mapper.KnowledgeCategoryMapper;
import com.example.ai.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class KnowledgeArticleService {

    @Resource
    private KnowledgeArticleMapper knowledgeArticleMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private KnowledgeCategoryMapper knowledgeCategoryMapper;

    /**
     * 查询文章详情（阅读次数 +1）
     */
    public KnowledgeArticleDetailDTO detail(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("文章ID不能为空");
        }
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        // 阅读次数 +1（数据库原子自增，避免并发覆盖）
        knowledgeArticleMapper.update(null, new LambdaUpdateWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getId, id)
                .setSql("read_count = IFNULL(read_count, 0) + 1"));
        int readCount = article.getReadCount() == null ? 1 : article.getReadCount() + 1;

        // 作者名称
        String authorName = null;
        if (article.getAuthorId() != null) {
            User author = userMapper.selectById(article.getAuthorId());
            if (author != null) {
                authorName = displayName(author);
            }
        }

        // 分类名称
        String categoryName = null;
        if (article.getCategoryId() != null) {
            KnowledgeCategory category = knowledgeCategoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                categoryName = category.getCategoryName();
            }
        }

        return KnowledgeArticleDetailDTO.builder()
                .id(article.getId())
                .categoryId(article.getCategoryId())
                .categoryName(categoryName)
                .title(article.getTitle())
                .summary(article.getSummary())
                .content(article.getContent())
                .coverImage(article.getCoverImage())
                .tags(article.getTags())
                .authorId(article.getAuthorId())
                .authorName(authorName)
                .readCount(readCount)
                .status(article.getStatus())
                .publishedAt(article.getPublishedAt())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }

    /**
     * 分页查询知识文章列表
     */
    public PageResultDTO<KnowledgeArticlePageDTO> page(KnowledgeArticlePageQueryDTO query) {
        long currentPage = parseLong(query.getCurrentPage(), 1L);
        long size = parseLong(query.getSize(), 10L);
        if (currentPage < 1) {
            currentPage = 1;
        }
        if (size < 1) {
            size = 10;
        }

        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<>();
        // 标题模糊查询
        if (StringUtils.hasText(query.getTitle())) {
            wrapper.like(KnowledgeArticle::getTitle, query.getTitle());
        }
        // 分类ID
        if (StringUtils.hasText(query.getCategoryId())) {
            Long categoryId = parseLong(query.getCategoryId(), null);
            if (categoryId != null) {
                wrapper.eq(KnowledgeArticle::getCategoryId, categoryId);
            }
        }
        // 状态
        if (StringUtils.hasText(query.getStatus())) {
            Integer status = parseInt(query.getStatus(), null);
            if (status != null) {
                wrapper.eq(KnowledgeArticle::getStatus, status);
            }
        }
        // 作者名称：先根据名称查到作者ID集合，再按作者ID过滤
        if (StringUtils.hasText(query.getAuthorName())) {
            List<Long> authorIds = findAuthorIdsByName(query.getAuthorName());
            if (authorIds.isEmpty()) {
                // 没有匹配的作者，直接返回空结果
                return PageResultDTO.<KnowledgeArticlePageDTO>builder()
                        .total(0L)
                        .currentPage(currentPage)
                        .size(size)
                        .records(Collections.emptyList())
                        .build();
            }
            wrapper.in(KnowledgeArticle::getAuthorId, authorIds);
        }

        // 默认按发布时间倒序
        wrapper.orderByDesc(KnowledgeArticle::getPublishedAt);

        Page<KnowledgeArticle> page = knowledgeArticleMapper.selectPage(
                new Page<>(currentPage, size), wrapper);

        // 批量解析作者名称
        List<Long> authorIds = page.getRecords().stream()
                .map(KnowledgeArticle::getAuthorId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> authorNameMap = resolveAuthorNames(authorIds);

        List<KnowledgeArticlePageDTO> records = page.getRecords().stream()
                .map(article -> entityToDTO(article, authorNameMap))
                .collect(Collectors.toList());

        return PageResultDTO.<KnowledgeArticlePageDTO>builder()
                .total(page.getTotal())
                .currentPage(page.getCurrent())
                .size(page.getSize())
                .records(records)
                .build();
    }

    /**
     * 编辑文章（id 由路径参数传入）
     * 标题、分类、内容必填；其余字段可选：为 null 的字段不更新，保持原值
     */
    public String update(String id, KnowledgeArticleUpdateDTO dto) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("文章ID不能为空");
        }
        KnowledgeArticle existing = knowledgeArticleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        // MyBatis-Plus 默认忽略 null 字段，仅更新调用方传入的非空字段
        KnowledgeArticle update = KnowledgeArticle.builder()
                .id(id)
                .title(dto.getTitle())
                .content(dto.getContent())
                .coverImage(dto.getCoverImage())
                .categoryId(dto.getCategoryId())
                .summary(dto.getSummary())
                .tags(dto.getTags())
                .build();
        knowledgeArticleMapper.updateById(update);
        return id;
    }

    /**
     * 修改文章状态（id 由路径参数传入）
     */
    public String updateStatus(String id, KnowledgeArticleStatusUpdateDTO dto) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("文章ID不能为空");
        }
        if (dto == null || dto.getStatus() == null) {
            throw new BusinessException("文章状态不能为空");
        }
        KnowledgeArticle existing = knowledgeArticleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        KnowledgeArticle update = KnowledgeArticle.builder()
                .id(id)
                .status(dto.getStatus())
                .build();
        knowledgeArticleMapper.updateById(update);
        return id;
    }

    /**
     * 删除文章（id 由路径参数传入）
     */
    public String delete(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("文章ID不能为空");
        }
        KnowledgeArticle existing = knowledgeArticleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        knowledgeArticleMapper.deleteById(id);
        return id;
    }

    /**
     * 新增或编辑文章
     * id 为空走新增逻辑，非空走编辑逻辑
     */
    public String save(KnowledgeArticleSaveDTO dto, Long authorId) {
        if (StringUtils.hasText(dto.getId())) {
            // 编辑：校验文章是否存在
            KnowledgeArticle existing = knowledgeArticleMapper.selectById(dto.getId());
            if (existing == null) {
                throw new BusinessException("文章不存在");
            }
            existing.setTitle(dto.getTitle());
            existing.setContent(dto.getContent());
            existing.setCoverImage(dto.getCoverImage());
            existing.setCategoryId(dto.getCategoryId());
            existing.setSummary(dto.getSummary());
            existing.setTags(dto.getTags());
            knowledgeArticleMapper.updateById(existing);
            return existing.getId();
        }

        // 新增
        KnowledgeArticle article = KnowledgeArticle.builder()
                .id(UUID.randomUUID().toString().replace("-", ""))
                .title(dto.getTitle())
                .content(dto.getContent())
                .coverImage(dto.getCoverImage())
                .categoryId(dto.getCategoryId())
                .summary(dto.getSummary())
                .tags(dto.getTags())
                .authorId(authorId)
                .readCount(0)
                .status(1)
                .publishedAt(LocalDateTime.now())
                .build();
        knowledgeArticleMapper.insert(article);
        return article.getId();
    }

    /**
     * 根据作者名称模糊查询作者ID集合
     */
    private List<Long> findAuthorIdsByName(String authorName) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(User::getUsername, authorName)
                .or()
                .like(User::getNickname, authorName);
        List<User> users = userMapper.selectList(wrapper);
        return users.stream()
                .map(User::getId)
                .collect(Collectors.toList());
    }

    /**
     * 批量解析作者名称，避免 N+1 查询
     */
    private Map<Long, String> resolveAuthorNames(List<Long> authorIds) {
        if (authorIds == null || authorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> users = userMapper.selectBatchIds(authorIds);
        return users.stream()
                .collect(Collectors.toMap(User::getId, this::displayName));
    }

    private String displayName(User user) {
        if (StringUtils.hasText(user.getNickname())) {
            return user.getNickname();
        }
        return user.getUsername();
    }

    /**
     * 实体转 DTO
     */
    private KnowledgeArticlePageDTO entityToDTO(KnowledgeArticle article, Map<Long, String> authorNameMap) {
        return KnowledgeArticlePageDTO.builder()
                .id(article.getId())
                .categoryId(article.getCategoryId())
                .title(article.getTitle())
                .summary(article.getSummary())
                .coverImage(article.getCoverImage())
                .tags(article.getTags())
                .authorId(article.getAuthorId())
                .authorName(authorNameMap.get(article.getAuthorId()))
                .readCount(article.getReadCount())
                .status(article.getStatus())
                .publishedAt(article.getPublishedAt())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }

    private Long parseLong(String value, Long defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private Integer parseInt(String value, Integer defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
