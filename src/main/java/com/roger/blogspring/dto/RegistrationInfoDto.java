package com.roger.blogspring.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class RegistrationInfoDto {
    @Size(min=2,max=10,message = "用户名长度在2到10之间")
    private String username;
    @Size(min=6,max=20,message = "密码长度在6到20之间")
    private String password;
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "邮箱格式不正确")
    private String email;

//    private MultipartFile avatar;
    private String avatar;

}
