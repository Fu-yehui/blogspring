package com.roger.blogspring.controller;

import com.roger.blogspring.dto.Result;
import com.roger.blogspring.dto.category.CategoryDto;
import com.roger.blogspring.dto.tag.TagDto;
import com.roger.blogspring.service.CategoryService;
import com.roger.blogspring.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tag")
public class TagController {
    @Autowired
    private TagService tagService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result<List<TagDto>> list() {
        return Result.success("标签列表获取成功！", tagService.getAllTags());
    }
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    public Result delete(@PathVariable("id")Long id) {
        tagService.delete(id);
        return Result.success("标签删除成功！",null);
    }
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Result add(@RequestBody @Validated TagDto tagDto) {
        tagService.add(tagDto);
        return Result.success("标签添加成功！", null);
    }
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(@RequestBody @Validated TagDto tagDto) {
        tagService.update(tagDto);
        return Result.success("标签修改成功！", null);
    }


}