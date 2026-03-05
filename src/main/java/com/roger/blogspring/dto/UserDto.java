package com.roger.blogspring.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

@Data
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String role;
    private int status;
    private String createdTime;
    private String updatedTime;
//    private String imageBase64;
}
