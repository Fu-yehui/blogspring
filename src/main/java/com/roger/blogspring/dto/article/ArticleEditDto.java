package com.roger.blogspring.dto.article;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ArticleEditDto {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Long userId;
    private Long categoryId;
    private List<Long> tagIds;
}
