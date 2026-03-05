package com.roger.blogspring.dao;

import com.roger.blogspring.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagDao {
    
    List<String> queryByArticleId(@Param("articleId") Long articleId);

    void deleteAllByArticleId(@Param("articleId") Long articleId);

    void insertArticleTag(@Param("articleId") Long articleId,@Param("tagId") Long tag);


    List<Tag> getAllTags();
    void add(Tag tag);
    Tag getTagByName(@Param("name") String name);
    void deleteById(@Param("id")Long id);
    void update(Tag tag);
    Tag getTagById(@Param("id")Long id);
    
}