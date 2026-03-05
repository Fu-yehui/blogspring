package com.roger.blogspring.controller;

import com.roger.blogspring.dto.Result;
import com.roger.blogspring.dto.category.CategoryDto;
import com.roger.blogspring.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public Result<List<CategoryDto>> all() {
        return Result.success("分类列表获取成功！", categoryService.getAllCategories());
    }

    @RequestMapping(value = "/add", method = RequestMethod.POST, consumes = "application/json")
    public Result add(@RequestBody @Validated CategoryDto categoryDto) {
        categoryService.add(categoryDto);
        return Result.success("分类添加成功！", null);
    }

    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    public Result delete(@PathVariable Long id) {
        return Result.success("分类删除成功！", categoryService.delete(id));
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST, consumes = "application/json")
    public Result update(@RequestBody @Validated CategoryDto categoryDto) {
        return Result.success("分类修改成功！", categoryService.update(categoryDto));
    }

}