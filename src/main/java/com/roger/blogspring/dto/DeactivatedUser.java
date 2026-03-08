package com.roger.blogspring.dto;

import com.roger.blogspring.entity.User;
import lombok.Data;

@Data
public class DeactivatedUser extends User {



    public DeactivatedUser() {
        setUsername("已注销");
        setAvatar("");
    }
}
