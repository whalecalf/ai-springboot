package com.example.ai.controller;

import cn.hutool.json.JSONUtil;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.ai.AIService.PsychologicalSupportService;
import com.example.ai.AIService.StructOutPut;
import com.example.ai.DTO.command.ConsultationSessionCreateDTO;
import com.example.ai.DTO.command.ConsultationStreamDTO;
import com.example.ai.common.Result;
import com.example.ai.common.ResultCode;
import com.example.ai.util.JwtTokenUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.result.view.Fragment;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Map;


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

    @PostMapping(value = "/stream",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamChat(@Valid @RequestBody ConsultationStreamDTO streamDto) {
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        if (userId == null) {
            return Flux.just(ServerSentEvent.<String>builder().event("error")
                    .data(JSONUtil.toJsonStr(Result
                            .error(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg(), "用户未登录")))
                    .build());
        }

        // 开始流式对话

        return psychologicalSupportService.streamPsychologicalChat(streamDto.getSessionId(), streamDto.getUserMessage())
                .map(Fragment-> {
                    return ServerSentEvent.<String>builder().event("message")
                            .data(
                                    JSONUtil.toJsonStr(Map.of("content",Fragment,"type","normal")
                                    )).build();

                })
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("{}")
                        .build()
                )).delayElements(Duration.ofMillis(50));
    }
}
