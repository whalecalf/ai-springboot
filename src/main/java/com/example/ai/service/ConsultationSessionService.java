package com.example.ai.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.DTO.command.ConsultationSessionPageQueryDTO;
import com.example.ai.DTO.response.ConsultationMessageResponseDTO;
import com.example.ai.DTO.response.ConsultationSessionPageDTO;
import com.example.ai.DTO.response.PageResultDTO;
import com.example.ai.entity.ConsultationMessage;
import com.example.ai.entity.ConsultationSession;
import com.example.ai.entity.User;
import com.example.ai.exception.BusinessException;
import com.example.ai.mapper.ConsultationMessageMapper;
import com.example.ai.mapper.ConsultationSessionMapper;
import com.example.ai.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsultationSessionService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ConsultationSessionMapper consultationSessionMapper;

    @Autowired
    private ConsultationMessageMapper consultationMessageMapper;
    @Autowired
    private BeanFactoryPostProcessor forceAutoProxyCreatorToUseClassProxying;

    public ConsultationSession createSession(Long userId, ConsultationSessionCreateDTO createDto){
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if(user != null){
            // 创建会话记录
            ConsultationSession consultationSession = ConsultationSession.builder()
                    .userId(userId)
                    .sessionTitle(createDto.getSessionTitle())
                    .status(1)
                    .startedAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            // 如果未提供标题
            if(StrUtil.isBlank(createDto.getSessionTitle())){
                consultationSession.setSessionTitle("咨询会话" + DateUtil.format(LocalDateTime.now(),"MM-dd HH:mm:ss"));
            }

            // 插入记录，MyBatis-Plus 会将自增主键回填到 id
            consultationSessionMapper.insert(consultationSession);
            return consultationSession;
        }

        return null;
    }

    /**
     * 分页查询当前用户的咨询会话列表
     */
    public PageResultDTO<ConsultationSessionPageDTO> page(ConsultationSessionPageQueryDTO query, Long userId) {
        long currentPage = parseLong(query == null ? null : query.getCurrentPage(), 1L);
        long size = parseLong(query == null ? null : query.getSize(), 10L);
        if (currentPage < 1) {
            currentPage = 1;
        }
        if (size < 1) {
            size = 10;
        }

        LambdaQueryWrapper<ConsultationSession> wrapper = new LambdaQueryWrapper<>();
        // 仅查询当前登录用户自己的会话
        wrapper.eq(ConsultationSession::getUserId, userId);
        // 会话标题模糊查询
        if (query != null && StrUtil.isNotBlank(query.getSessionTitle())) {
            wrapper.like(ConsultationSession::getSessionTitle, query.getSessionTitle().trim());
        }
        // 会话状态
        if (query != null && StrUtil.isNotBlank(query.getStatus())) {
            Integer status = parseInt(query.getStatus());
            if (status != null) {
                wrapper.eq(ConsultationSession::getStatus, status);
            }
        }
        // 按会话创建时间倒序（last_message_at 列已删除，最新消息时间返回时由消息表实时计算）
        wrapper.orderByDesc(ConsultationSession::getCreatedAt);

        Page<ConsultationSession> page = consultationSessionMapper.selectPage(new Page<>(currentPage, size), wrapper);

        // 批量解析用户昵称，避免 N+1 查询
        List<Long> userIds = page.getRecords().stream()
                .map(ConsultationSession::getUserId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> nicknameMap = resolveUserNicknames(userIds);

        // 批量统计每个会话的消息数量及最新一条消息时间
        List<Long> sessionIds = page.getRecords().stream()
                .map(ConsultationSession::getId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Integer> messageCountMap = new java.util.HashMap<>();
        Map<Long, LocalDateTime> lastMessageAtMap = new java.util.HashMap<>();
        if (!sessionIds.isEmpty()) {
            LambdaQueryWrapper<ConsultationMessage> messageWrapper = new LambdaQueryWrapper<>();
            messageWrapper.in(ConsultationMessage::getSessionId, sessionIds)
                    .select(ConsultationMessage::getSessionId, ConsultationMessage::getCreatedAt);
            List<ConsultationMessage> messages = consultationMessageMapper.selectList(messageWrapper);
            for (ConsultationMessage message : messages) {
                Long sid = message.getSessionId();
                if (sid == null) {
                    continue;
                }
                // 统计消息条数
                messageCountMap.merge(sid, 1, Integer::sum);
                // 记录最新一条消息的创建时间
                LocalDateTime createdAt = message.getCreatedAt();
                if (createdAt != null) {
                    LocalDateTime existing = lastMessageAtMap.get(sid);
                    if (existing == null || createdAt.isAfter(existing)) {
                        lastMessageAtMap.put(sid, createdAt);
                    }
                }
            }
        }

        List<ConsultationSessionPageDTO> records = page.getRecords().stream()
                .map(session -> entityToPageDTO(
                        session,
                        nicknameMap.get(session.getUserId()),
                        messageCountMap.getOrDefault(session.getId(), 0),
                        lastMessageAtMap.get(session.getId())))
                .collect(Collectors.toList());

        return PageResultDTO.<ConsultationSessionPageDTO>builder()
                .total(page.getTotal())
                .currentPage(page.getCurrent())
                .size(page.getSize())
                .records(records)
                .build();
    }

    /**
     * 获取指定会话的全部消息，按消息ID升序排列
     */
    public List<ConsultationMessageResponseDTO> listMessages(Long sessionId, Long userId) {
        ConsultationSession session = consultationSessionMapper.selectById(sessionId);
        if (session == null || !userId.equals(session.getUserId())) {
            throw new BusinessException("会话不存在或无权访问");
        }

        LambdaQueryWrapper<ConsultationMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsultationMessage::getSessionId, sessionId)
                .orderByAsc(ConsultationMessage::getId);

        List<ConsultationMessage> messages = consultationMessageMapper.selectList(wrapper);
        return messages.stream()
                .map(this::messageToDTO)
                .collect(Collectors.toList());
    }

    private ConsultationMessageResponseDTO messageToDTO(ConsultationMessage message) {
        ConsultationMessageResponseDTO dto = new ConsultationMessageResponseDTO();
        dto.setId(message.getId());
        dto.setSessionId(message.getSessionId());
        dto.setSenderType(message.getSenderType());
        dto.setSenderTypeDesc(message.getSenderTypeDesc());
        dto.setMessageType(message.getMessageType());
        dto.setMessageTypeDesc(message.getMessageTypeDesc());
        dto.setContent(message.getContent());
        dto.setEmotionTag(message.getEmotionTag());
        dto.setAiModel(message.getAiModel());
        dto.setCreatedAt(message.getCreatedAt());
        dto.calculateContentLength();
        return dto;
    }

    private Map<Long, String> resolveUserNicknames(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream().collect(Collectors.toMap(User::getId, user -> {
            if (StrUtil.isNotBlank(user.getNickname())) {
                return user.getNickname();
            }
            return user.getUsername();
        }));
    }

    private ConsultationSessionPageDTO entityToPageDTO(ConsultationSession session, String userNickname,
                                                      Integer messageCount, LocalDateTime lastMessageAt) {
        return ConsultationSessionPageDTO.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .userNickname(userNickname)
                .sessionTitle(session.getSessionTitle())
                .status(session.getStatus())
                .messageCount(messageCount)
                .startedAt(session.getStartedAt())
                .lastMessageAt(lastMessageAt)
                .endedAt(session.getEndedAt())
                .lastEmotionAnalysis(session.getLastEmotionAnalysis())
                .lastEmotionUpdatedAt(session.getLastEmotionUpdatedAt())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    private long parseLong(String value, long defaultValue) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private Integer parseInt(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
