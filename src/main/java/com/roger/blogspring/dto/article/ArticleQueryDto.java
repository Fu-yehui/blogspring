package com.roger.blogspring.dto.article;

import lombok.Data;

import javax.validation.constraints.Size;

@Data
public class ArticleQueryDto {
    @Size(max = 100, message = "搜索关键字不能超过100个字符")
    private String keyword;
    private Long categoryId;
    private Long[] tagIds;
    private int pageNum;
    private int pageSize;
    private boolean sortByDate;
    private boolean sortByViews;
    private boolean sortByComments;
    private boolean sortByLikes;
    private boolean sortByDesc;
}
