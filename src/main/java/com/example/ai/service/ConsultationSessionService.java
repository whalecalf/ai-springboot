package com.example.ai.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.entity.ConsultationSession;
import com.example.ai.entity.User;
import com.example.ai.mapper.ConsultationSessionMapper;
import com.example.ai.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsultationSessionService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ConsultationSessionMapper consultationSessionMapper;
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
                    .messageCount(0)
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
}
