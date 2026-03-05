package com.roger.blogspring.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class PasswordDto {
    @NotNull
    private Long userId;
    @Size(min=6,max=20,message = "原密码长度在6到20之间")
    private String password;
    @Size(min=6,max=20,message = "新密码长度在6到20之间")
    private String newPassword;
}
