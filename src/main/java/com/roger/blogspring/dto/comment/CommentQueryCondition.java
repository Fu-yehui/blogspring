package com.roger.blogspring.dto.comment;

import lombok.Data;

@Data
public class CommentQueryCondition {
    private Long articleId;
    private int offset;
    private int size;
    private String orderByClause;
}
