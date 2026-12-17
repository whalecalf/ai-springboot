package com.example.ai.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.ai.DTO.command.UserLoginCommandDTO;
import com.example.ai.DTO.command.UserRegisterCommandDTO;
import com.example.ai.DTO.response.UserLoginResponseDTO;
import com.example.ai.common.Result;
import com.example.ai.service.UserService;
import com.example.ai.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class User {
    @Resource
    private UserService userService;

    // 用户登录接口
    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO commandDTO){
        System.out.println(commandDTO.getUsername());
        System.out.println(commandDTO.getPassword());
//        调用服务层方法
        UserLoginResponseDTO result = userService.login(commandDTO);
        System.out.println(result);

        return Result.ok(result);
    }

    // 用户注册接口
    @PostMapping("/add")
    public Result<UserLoginResponseDTO.UserDetailDTO> register(@Valid @RequestBody UserRegisterCommandDTO userRegisterCommandDTO){
       UserLoginResponseDTO.UserDetailDTO result = userService.register(userRegisterCommandDTO);
       return Result.ok(result);
    }

    // 获取当前用户
    @GetMapping("/current")
    public Result<UserLoginResponseDTO.UserDetailDTO> getCurrentUser(){
        // 从token中解析出用户的id
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        UserLoginResponseDTO.UserDetailDTO result = userService.getUserById(userId);
        return Result.ok(result);
    }
}
