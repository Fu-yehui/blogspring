package com.roger.blogspring.service;

import com.roger.blogspring.dto.category.CategoryDto;

import java.util.List;

public interface CategoryService {

    List<CategoryDto> getAllCategories();

    Long add(CategoryDto categoryDto);

    Long delete(Long id);

    Long update(CategoryDto categoryDto);
    
}