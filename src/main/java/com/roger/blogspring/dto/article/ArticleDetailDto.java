package com.roger.blogspring.dto.article;

import lombok.Data;

import java.util.List;

@Data
public class ArticleDetailDto {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Long userId;
    private String username;
    private Long categoryId;
    private String categoryName;
    private Long[] tagIds;
    private List<String> tagNames;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private int status;
    private int isTop;
    private String createdTime;
    private String updatedTime;
}
