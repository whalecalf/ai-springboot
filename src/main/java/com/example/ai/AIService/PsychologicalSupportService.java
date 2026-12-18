package com.example.ai.AIService;

import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.entity.ConsultationSession;
import com.example.ai.service.ConsultationMessageService;
import com.example.ai.service.ConsultationSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PsychologicalSupportService {
    @Autowired
    private ConsultationSessionService consultationSessionService;

    @Autowired
    private ConsultationMessageService consultationMessageService;

    public StructOutPut.StreamChatSession startSession(Long userId, ConsultationSessionCreateDTO consultationSessionCreateDTO){
        // 创建数据库会话记录
        ConsultationSession consultationSession = consultationSessionService.createSession(userId, consultationSessionCreateDTO);

        // 将初始用户信息保存到Message表
        consultationMessageService.saveUserMessage(consultationSession.getId(), consultationSessionCreateDTO.getInitialMessage(), null);

        // 创建会话信息
        String sessionId = "session_"+consultationSession.getId().toString();
        return new StructOutPut.StreamChatSession(
                sessionId,
                userId,
                consultationSessionCreateDTO.getInitialMessage(),
                System.currentTimeMillis(),
                System.currentTimeMillis()+86400000L,
                1,
                "ACTIVE"
        );
    }
}
