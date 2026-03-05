package com.roger.blogspring.entity;

import lombok.Data;

import java.util.Date;

/*
字段名	类型	约束	说明
id	bigint	PK, auto_increment	用户ID
username	varchar(50)	unique, not null	用户名
password	varchar(100)	not null	加密密码
email	varchar(100)	unique	邮箱
avatar	varchar(255)		头像URL
role	varchar(20)	not null	角色：ROLE_USER, ROLE_ADMIN
status	tinyint	default 1	状态：1-启用，0-禁用
created_time	datetime		注册时间
updated_time	datetime		更新时间
*/

@Data
public class User {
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
