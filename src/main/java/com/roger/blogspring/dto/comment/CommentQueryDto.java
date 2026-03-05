package com.roger.blogspring.dto.comment;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CommentQueryDto {
    @NotNull
    private Long articleId;
    private int pageNum;
    private int pageSize;
    private boolean sortByLikeCount;
    private boolean sortByCreateTime;
    private boolean sortByAsc;
}
