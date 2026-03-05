package com.roger.blogspring.entity;

import lombok.Data;

@Data
public class ArticleQueryCondition {
    private String keyword;
    private Long categoryId;
    private Long[] tagIds;
    private int offset;
    private int limit;
    private String orderByClause;
}
