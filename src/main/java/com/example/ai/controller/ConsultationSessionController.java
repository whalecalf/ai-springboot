package com.example.ai.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.ai.DTO.command.ConsultationSessionPageQueryDTO;
import com.example.ai.DTO.response.ConsultationMessageResponseDTO;
import com.example.ai.DTO.response.ConsultationSessionPageDTO;
import com.example.ai.DTO.response.PageResultDTO;
import com.example.ai.common.Result;
import com.example.ai.common.ResultCode;
import com.example.ai.service.ConsultationSessionService;
import com.example.ai.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 咨询会话接口
 */
@RestController
@RequestMapping({"/psychological-chat", "/api/psychological-chat"})
public class ConsultationSessionController {

    @Resource
    private ConsultationSessionService consultationSessionService;

    /**
     * 分页获取当前登录用户的咨询会话列表
     * GET /psychological-chat/sessions?currentPage=1&size=10&status=1&sessionTitle=xxx
     */
    @GetMapping("/sessions")
    public Result<PageResultDTO<ConsultationSessionPageDTO>> getSessionPage(ConsultationSessionPageQueryDTO query) {
        String token = JwtTokenUtil.getCurrentToken();
        if (token == null) {
            return Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), null);
        }
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        if (userId == null) {
            return Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), null);
        }
        return Result.ok(consultationSessionService.page(query, userId));
    }

    /**
     * 获取指定会话的消息列表，按消息ID升序排列
     * GET /psychological-chat/sessions/{sessionId}/messages
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ConsultationMessageResponseDTO>> getSessionMessages(@PathVariable("sessionId") Long sessionId) {
        String token = JwtTokenUtil.getCurrentToken();
        if (token == null) {
            return Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), null);
        }
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        if (userId == null) {
            return Result.error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), null);
        }
        return Result.ok(consultationSessionService.listMessages(sessionId, userId));
    }
}
