package com.roger.blogspring.vo;

import lombok.Data;

import java.util.Date;

@Data
public class UserVo {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String avatar;
    private String role;
    private int status;
    private Date createdTime;
    private Date updatedTime;
}
