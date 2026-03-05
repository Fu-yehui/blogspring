package com.roger.blogspring.dto.article;

import lombok.Data;

@Data
public class ArticleLikeDto {
    private Long userId;
    private Long articleId;
    private Boolean isLiked;
}
