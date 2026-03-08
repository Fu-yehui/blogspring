package com.roger.blogspring.dto.comment;

import lombok.Data;

@Data
public class CommentCounter {
    private Long rootCommentId;
    private int childrenCommentCount;
}
