package com.roger.blogspring.service.impl;

import com.roger.blogspring.dao.CategoryDao;
import com.roger.blogspring.dto.category.CategoryDto;
import com.roger.blogspring.entity.Category;
import com.roger.blogspring.exception.UserException;
import com.roger.blogspring.service.CategoryService;
import com.roger.blogspring.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryDao categoryDao;

    @Override
    public List<CategoryDto> getAllCategories() {
        return categoryDao.getAllCategories().stream().map(this::conventToCategoryDto).collect(Collectors.toList());
    }

    @Override
    public Long add(CategoryDto categoryDto) {
        validateCategoryIsExistByName(categoryDto.getName());
        try {
            return categoryDao.insert(conventToCategory(categoryDto));
        } catch (Exception e) {
            System.err.println(e.getMessage());
            throw new UserException("标签添加失败!");
        }
    }

    @Override
    public Long delete(Long id) {
        validateCategoryIsExistById(id);
        try {
            return categoryDao.delete(id);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            throw new UserException("标签删除失败!");
        }
    }

    @Override
    public Long update(CategoryDto categoryDto) {
        validateCategoryIsExistById(categoryDto.getId());
        try {
            return categoryDao.update(conventToCategory(categoryDto));
        } catch (Exception e) {
            System.err.println(e.getMessage());
            throw new UserException("标签更新失败!");
        }
    }

    private void validateCategoryIsExistById(Long id) {
        if (categoryDao.getCategoryById(id) == null) {
            throw new UserException("标签不存在！");
        }
    }
    private void validateCategoryIsExistByName(String name) {
        if (categoryDao.getCategoryByName(name) != null) {
            throw new UserException("标签已存在！");
        }
    }

    private CategoryDto conventToCategoryDto(Category category) {
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setId(category.getId());
        categoryDto.setName(category.getName());
        categoryDto.setDescription(category.getDescription());
        categoryDto.setCreatedTime(DateUtil.format(category.getCreatedTime()));
        return categoryDto;
    }

    private Category conventToCategory(CategoryDto categoryDto) {
        Category category = new Category();
        category.setId(categoryDto.getId());
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        return category;
    }
}