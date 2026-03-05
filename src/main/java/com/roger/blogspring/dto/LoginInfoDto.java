package com.roger.blogspring.dto;




import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class LoginInfoDto {
    @NotEmpty(message = "用户名或者邮箱不能为空")
    private String identifier;
    @Size(min=6,max=20,message = "密码长度在6到20之间")
    private String password;
}
