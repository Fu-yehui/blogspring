package com.roger.blogspring.dao;

import com.roger.blogspring.entity.Article;
import com.roger.blogspring.entity.ArticleQueryCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleDao {

    List<Article> queryPreview(ArticleQueryCondition condition);

    int count(ArticleQueryCondition condition);

    Article queryById(@Param("id")Long id);

    Long deleteById(@Param("id")Long id);

    Long insert(Article article);

    Long update(Article article);

    String getCoverImageById(@Param("id")Long id);

    void incrementViewCount(@Param("id")Long id,@Param("viewIncrement")int viewIncrement);
    void incrementLikeCount(@Param("id")Long id,@Param("likeIncrement")int likeIncrement);

    List<Article> queryByIds(@Param("ids")List<Long> ids);


    
}