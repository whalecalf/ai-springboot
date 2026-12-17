package com.example.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.ai.enumClass.UserStatus;
import com.example.ai.enumClass.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 用户实体类
@Data
@TableName("user")
@Builder
public class User {
    // 用户id
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6到100个字符之间")
    private String password;
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    @Min(value = 0, message = "性别取值不正确")
    @Max(value = 2, message = "性别取值不正确")
    private Integer gender;
    @Size(max = 255, message = "头像地址长度不能超过255个字符")
    private String avatar;
    @Min(value = 0, message = "用户类型取值不正确")
    private Integer userType;
    @Min(value = 0, message = "状态取值不正确")
    @Max(value = 1, message = "状态取值不正确")
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 是否为正常状态
     */
    public boolean isActive(){
        return UserStatus.NORMAL.getCode().equals(this.status);
    }

    /**
     * 获取用户类型显示名称
     * @return 用户类型显示名称
     */
    public String getUserTypeDisplayName(){
        try {
            return UserType.fromCode(userType).getDescription();
        } catch (IllegalArgumentException e) {
            return "未知";
        }
    }

    /**
     * 获取状态显示名称
     * @return 状态显示名称
     */
    public String getStatusDisplayName(){
        try {
            return UserStatus.fromCode(status).getDescription();
        } catch (IllegalArgumentException e) {
            return "未知";
        }
    }

    /**
     * 获取性别显示名称
     * @return 性别显示名称
     */
    public String getGenderDisplayName(){
        if (gender == null) {
            return "未知";
        }
        switch (gender) {
            case 1:
                return "男";
            case 2:
                return "女";
            default:
                return "未知";
        }
    }


}