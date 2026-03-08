package com.roger.blogspring.dto.article;

import lombok.Data;

@Data
public class DynamicDataDto {

    private int viewCount;
    private int likeCount;
    private int commentCount;
}
