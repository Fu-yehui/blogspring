package com.roger.blogspring.dto.article;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class ArticleLikeDto {
    private Long userId;
    @NotNull(message = "文章id不能为空")
    private Long articleId;
    private Boolean isLiked;
    private Integer likeCount;
}
