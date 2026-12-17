package com.example.ai.config;

import com.example.ai.util.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.AntPathMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final AntPathMatcher antPathMatcher = new AntPathMatcher();

    // 公共路径，不需要认证即可访问
    private static final String[] PUBLIC_PATHS = {
            "/",
            "/api/test",
            "/api/user/login",
            "/api/user/add",
    };

    public static Boolean isPublicPath(String requestUri){
        for(String publicPath : PUBLIC_PATHS){
            if(antPathMatcher.match(publicPath, requestUri)){
                return true;
            }
        }
        return false;
    }

    @Bean
    public  JwtAuthFilter jwtAuthFilter(){
        return new JwtAuthFilter();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)  throws Exception {
           http // 禁用CSRF保护(API服务通常不需要)
                .csrf(AbstractHttpConfigurer::disable)
                   // 配置会话管理为无状态(JWT需要)
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                   // 配置请求授权规则
                .authorizeHttpRequests((auth->auth.requestMatchers(PUBLIC_PATHS).permitAll().anyRequest().authenticated()))
                   // 添加JWT认证过滤器
                .addFilterBefore(jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class)
        ;

        return http.build();
    }
}
