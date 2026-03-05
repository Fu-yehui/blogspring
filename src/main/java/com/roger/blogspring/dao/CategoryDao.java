package com.roger.blogspring.dao;

import com.roger.blogspring.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryDao {
    
    String queryByArticleId(@Param("articleId") Long articleId);

    Category getCategoryById(@Param("id") Long id);

    Category getCategoryByName(@Param("name") String name);

    List<Category> getAllCategories();

    Long insert(Category category);

    Long delete(@Param("id") Long id);

    Long update(Category category);
}