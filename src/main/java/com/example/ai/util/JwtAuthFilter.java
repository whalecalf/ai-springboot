package com.example.ai.util;

import cn.hutool.json.JSONUtil;
import com.example.ai.DTO.response.UserLoginResponseDTO;
import com.example.ai.common.ResultCode;
import com.example.ai.config.SecurityConfig;
import com.example.ai.enumClass.UserStatus;
import com.example.ai.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {
    @Resource
    private UserService userService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 公共路径（登录、注册等）无需校验 token，直接放行
        return SecurityConfig.isPublicPath(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        //获取请求的URI和方法
        String requestUri = request.getRequestURI();
        String requestMethod = request.getMethod();
        // 1.提取JWT token
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        if(StringUtils.hasText(token)){
            // 2.验证token（捕获解析/校验异常，统一按无效 token 处理）
            JwtTokenUtil.TokenVerificationResult tokenVerificationResult;
            try {
                tokenVerificationResult = JwtTokenUtil.validateToken(token);
            } catch (Exception e) {
                // token 非法（格式错误、被篡改、签名不匹配等）
                clearSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
            if(tokenVerificationResult !=null && tokenVerificationResult.isValid()){
                // 3.查询用户信息验证用户的状态
                UserLoginResponseDTO.UserDetailDTO userDetailDTO = userService.getUserById(tokenVerificationResult.getUserId());
                System.out.println(JSONUtil.parseObj(userDetailDTO));
                if(userDetailDTO!=null && UserStatus.NORMAL.getCode().equals(userDetailDTO.getStatus())){
                    // 4.创建Spring Security认证对象
                    List<SimpleGrantedAuthority> authoritiesList = Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_" + tokenVerificationResult.getRoleType())
                    );
                    // 创建UsernamePasswordAuthenticationToken对象
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            tokenVerificationResult.getUsername(),
                            null,
                            authoritiesList
                    );
                    // 设置Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    // 将token添加到请求头中，方便后续使用
                    request.setAttribute("jwtToken", token);
                }else{
                    // 清理上下文
                    clearSecurityContext();
                    ResponseUtil.writeError(response,ResultCode.TOKEN_ACCESS_DENIED);
                }
            }else{
                // 清理上下文
                clearSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
        }else{
            // 清理上下文
            clearSecurityContext();
            ResponseUtil.writeError(response, ResultCode.ACCESS_UNAUTHORIZED);
            return;
        }

        // 继续过滤器链
        chain.doFilter(request, response);
    }

    // 清理Spring Security上下文
    private void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}