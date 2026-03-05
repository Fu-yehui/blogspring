package com.roger.blogspring.dto.article;

import lombok.Data;

import java.util.List;

@Data
public class ArticlePreviewDto {
    private Long id;
    private String title;
    private String summary;
    private String coverImage;
    private String username;
    private List<String> tags;
    private String category;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private int status;
    private int isTop;
    private String createdTime;
    private String updatedTime;
}
