package com.roger.blogspring.dto.article;

import lombok.Data;

import java.util.List;

@Data
public class ArticlePublishDto {
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Long userId;
    private Long categoryId;
    private int status;
    private List<Long> tagIds;
}
