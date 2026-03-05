package com.roger.blogspring.service;

import com.roger.blogspring.dto.comment.CommentDto;
import com.roger.blogspring.dto.comment.CommentQueryDto;

import java.util.List;

public interface CommentService {

    List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto);

    int countRootCommentsByArticleId(Long articleId);
}