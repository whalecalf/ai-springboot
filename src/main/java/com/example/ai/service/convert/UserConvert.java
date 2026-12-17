package com.example.ai.service.convert;

import com.example.ai.DTO.command.UserRegisterCommandDTO;
import com.example.ai.DTO.response.UserLoginResponseDTO;
import com.example.ai.entity.User;
import com.example.ai.enumClass.UserStatus;

import java.time.LocalDateTime;

public class UserConvert {
    // 构建响应DTO
    public static UserLoginResponseDTO.UserDetailDTO entityToUserDetailDTO(User user){
        return UserLoginResponseDTO.UserDetailDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .genderDisplayName(user.getGenderDisplayName())
                .birthday(user.getBirthday())
                .userType(user.getUserType())
                .userTypeDisplayName(user.getUserTypeDisplayName())
                .status(user.getStatus())
                .statusDisplayName(user.getStatusDisplayName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static UserLoginResponseDTO entityToLoginResponse(String token,UserLoginResponseDTO.UserDetailDTO userInfo) {
        return UserLoginResponseDTO.builder()
                .userInfo(userInfo)
                .token(token)
                .roleType(userInfo.getUserType().toString())
                .build();
    }

    public static User registerCommandToEntity(UserRegisterCommandDTO commandDTO, String encodedPassword){
        return User.builder()
                .username(commandDTO.getUsername().trim())
                .email(commandDTO.getEmail().trim())
                .phone(commandDTO.getPhone().trim())
                .nickname(commandDTO.getNickname().trim())
                .gender(commandDTO.getGender())
                .birthday(commandDTO.getBirthday())
                .userType(commandDTO.getUserType())
                .status(UserStatus.NORMAL.getCode())
                .password(encodedPassword)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

}