package com.example.ai.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.ai.AIService.PsychologicalSupportService;
import com.example.ai.AIService.StructOutPut;
import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.common.Result;
import com.example.ai.util.JwtTokenUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/psychologicalChat")
public class PsychologicalChat {
    @Autowired
    private PsychologicalSupportService psychologicalSupportService;

    @RequestMapping("/session/chat")
    public Result<?> chat(){
        return null;
    }

    @RequestMapping("/session/start")
    public Result<?> start(@Valid @RequestBody ConsultationSessionCreateDTO consultationSessionCreateDTO){
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        StructOutPut.StreamChatSession session = psychologicalSupportService.startSession(userId, consultationSessionCreateDTO);
        return Result.ok(session);
    }
}
