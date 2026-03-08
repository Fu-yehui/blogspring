package com.roger.blogspring.dto.comment;

import com.roger.blogspring.dto.ListDto;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CommentDto {
    private Long id;
    private String content;
    private Long articleId;
    private Long userId;
    private String username;
    private Long parentId;
    private String userAvatar;
    private int likeCount;
    private String createdTime;
    private List<CommentDto> childrens;
    private Long replyToUserId;
    private String replyToUsername;
    private Long rootId;
    private int replyCount;
}
