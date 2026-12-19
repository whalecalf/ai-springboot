package com.example.ai.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 咨询流式对话请求参数
 */
@Data
public class ConsultationStreamDTO {

    /** 会话ID */
    @NotBlank(message = "sessionId不能为空")
    private String sessionId;

    /** 用户发送的消息内容 */
    @NotBlank(message = "初始消息不能为空")
    @Size(max = 2000, message = "初始消息长度不能超过2000个字符")
    private String userMessage;
}
