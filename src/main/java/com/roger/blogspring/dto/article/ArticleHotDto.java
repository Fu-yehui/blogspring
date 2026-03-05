package com.roger.blogspring.dto.article;

import lombok.Data;

@Data
public class ArticleHotDto {
    private Long id;
    private String title;
    private int hot;
}
