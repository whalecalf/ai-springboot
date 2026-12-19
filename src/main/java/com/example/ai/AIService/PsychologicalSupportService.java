package com.example.ai.AIService;

import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.DTO.response.ConsultationMessageResponseDTO;
import com.example.ai.entity.ConsultationSession;
import com.example.ai.service.ConsultationMessageService;
import com.example.ai.service.ConsultationSessionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;


@Service
public class PsychologicalSupportService {

    @Autowired
    @Qualifier("deepseek")
    private ChatClient chatClient;

    @Autowired
    private ConsultationSessionService consultationSessionService;

    @Autowired
    private ConsultationMessageService consultationMessageService;
    @Autowired
    private ChatMemory chatMemory;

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

    public Flux<String> streamPsychologicalChat(String sessionId, String userMessage){
        // 创建响应流
        return Flux.create(sink -> {
            // sink.next() 发布数据
            // sink.complete() 完成流
            // sink.error() 发布错误
            Long dbSessionId = extractSessionId(sessionId);
            if (dbSessionId == null) {
                sink.error(new RuntimeException("会话ID格式错误"));
                return;
            }

            // 是否为初始消息
            boolean isInitialMessage = false;

            // 检查是否为初始消息
            Integer messageCount = consultationMessageService.getMessageCountBySessionId(dbSessionId);
            if (messageCount == 1){
                ConsultationMessageResponseDTO lastMessage = consultationMessageService.getLastMessageBySessionId(dbSessionId);
                if(lastMessage != null && lastMessage.getSenderType() == 1 && userMessage.equals(lastMessage.getContent())){
                    isInitialMessage = true;
                }
            }

            if(!isInitialMessage){
                // 保存用户消息到数据库
                consultationMessageService.saveUserMessage(dbSessionId, userMessage, null);
            }

            // 进行流式对话
            // 生成对话记忆管理
            String conversationId = "conversation_"+sessionId;
            // 构建系统提示词
            List<Message> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(userMessage));
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT)
            ));

            // 用于存储完整的AI响应
            StringBuilder aiResponse = new StringBuilder();

            // 使用chatClient发送消息到deepseek
            chatClient.prompt(prompt)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .content()
                    .doOnNext(Fragment-> {
                        aiResponse.append(Fragment);
                        sink.next(Fragment);
                    })
                    .doOnComplete(() -> {
                        String completeRes = aiResponse.toString();
                        // 将AI响应保存到数据库表
                        consultationMessageService.saveAIMessage(dbSessionId, completeRes, "deepseek");
                        // 添加AI回复到chatMemory
                        List<Message> aiMessages = new ArrayList<>();
                        aiMessages.add(new AssistantMessage(completeRes));
                        chatMemory.add(conversationId, aiMessages);
                        sink.complete();

                    })
                    .doOnError(error -> sink.error(error))
                    .subscribe(); //订阅并启动对话
            ;

        });
    }

    // 获取参数中的sessionId
    public Long extractSessionId(String sessionId){
        if (sessionId != null && sessionId.startsWith("session_")) {
            return Long.parseLong(sessionId.substring("session_".length()));
        }
        return null;
    }


}
