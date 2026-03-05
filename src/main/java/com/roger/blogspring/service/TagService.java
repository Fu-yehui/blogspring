package com.roger.blogspring.service;

import com.roger.blogspring.dto.tag.TagDto;

import java.util.List;

public interface TagService {

    List<TagDto> getAllTags();
    void add(TagDto tagDto);
    void delete(Long id);
    void update(TagDto tagDto);
    
}