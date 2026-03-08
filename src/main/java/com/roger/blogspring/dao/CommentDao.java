package com.roger.blogspring.dao;

import com.roger.blogspring.dto.comment.CommentCounter;
import com.roger.blogspring.dto.comment.CommentQueryCondition;
import com.roger.blogspring.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentDao {
    
    int queryCountByArticleId(@Param("articleId") Long articleId);

    List<Comment> queryRootCommentsByArticleId(CommentQueryCondition condition);

    List<Comment> queryChildrenCommentsByParentId(@Param("parentId") Long parentId, @Param("offset") int offset, @Param("size") int size);

    int countRootCommentsByArticleId(@Param("articleId") Long articleId);

    int countChildrenCommentByParentId(@Param("parentId") Long parentId);

    List<Comment> queryAllCommentsByArticle(CommentQueryCondition condition);

    List<Comment> queryChildrenCommentsByRootIds( @Param("ids")List<Long> ids);

    List<CommentCounter> queryCommentCountersByRootCommentIds( @Param("ids")List<Long> ids);
}