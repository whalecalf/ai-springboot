package com.example.ai.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ai.DTO.command.UserLoginCommandDTO;
import com.example.ai.DTO.command.UserRegisterCommandDTO;
import com.example.ai.DTO.response.UserLoginResponseDTO;
import com.example.ai.common.Result;
import com.example.ai.entity.User;
import com.example.ai.enumClass.UserType;
import com.example.ai.exception.BusinessException;
import com.example.ai.mapper.UserMapper;
import com.example.ai.service.convert.UserConvert;
import com.example.ai.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();

    public UserLoginResponseDTO login(UserLoginCommandDTO commandDTO){
        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername,commandDTO.getUsername())
                .or()
                .eq(User::getEmail,commandDTO.getUsername());
        // 调用MP API查询
        User user = userMapper.selectOne(queryWrapper);
//        System.out.println(user);
        // 判断用户是否存在
        if(user == null){
            throw new BusinessException("用户不存在");
        }

        // 校验密码
        String inputPassword = commandDTO.getPassword().trim();
        if(!passwordEncoder.matches(inputPassword,user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 校验用户状态
        if(!user.isActive()){
            throw new BusinessException("用户状态异常，请联系管理员");
        }

        //  生成token
        String token = JwtTokenUtil.generateToken(user.getId(),user.getUsername(),user.getUserType());
        System.out.println("token " + token);

        UserLoginResponseDTO.UserDetailDTO userInfo = UserConvert.entityToUserDetailDTO(user);

        return UserConvert.entityToLoginResponse(token,userInfo);
    }

    public UserLoginResponseDTO.UserDetailDTO register(UserRegisterCommandDTO commandDTO){
        System.out.println(JSONUtil.parse(commandDTO));
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername,commandDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        if(user != null){
            throw new BusinessException("用户名已存在");
        }
        // 检查邮箱是否已存在
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail,commandDTO.getEmail());
        user = userMapper.selectOne(queryWrapper);
        if(user != null){
            throw new BusinessException("邮箱已存在");
        }

        // 用户类型
        if(!UserType.isValidCode(commandDTO.getUserType())){
            throw new BusinessException("用户类型无效");
        }

        // 创建用户
        String password = commandDTO.getPassword().trim();
        String encodedPassword = passwordEncoder.encode(password);
        User newUser = UserConvert.registerCommandToEntity(commandDTO,encodedPassword);
        userMapper.insert(newUser);
        return UserConvert.entityToUserDetailDTO(newUser);
    }

    public UserLoginResponseDTO.UserDetailDTO getCurrentUser(){
        return null;
    }

    public UserLoginResponseDTO.UserDetailDTO getUserById(Long userId){
        User user = userMapper.selectById(userId);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        return UserConvert.entityToUserDetailDTO(user);
    }
}
