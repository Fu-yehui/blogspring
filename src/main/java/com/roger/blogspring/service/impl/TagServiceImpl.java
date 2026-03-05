package com.roger.blogspring.service.impl;

import com.roger.blogspring.dao.TagDao;
import com.roger.blogspring.dto.tag.TagDto;
import com.roger.blogspring.entity.Tag;
import com.roger.blogspring.exception.UserException;
import com.roger.blogspring.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {
    @Autowired
    private TagDao tagDao;

    @Override
    public List<TagDto> getAllTags() {
        return tagDao.getAllTags().stream().map(this::convertToTagDto).collect(Collectors.toList());
    }

    @Override
    public void add(TagDto tagDto) {
        if(tagDao.getTagByName(tagDto.getName())!=null){
            throw new UserException("标签名称已存在");
        }
        try{
            tagDao.add(convertToTag(tagDto));
        }catch (Exception e){
            throw new UserException("添加标签失败");
        }
    }

    @Override
    public void delete(Long id) {
        if (tagDao.getTagById(id) == null) {
            throw new UserException("标签不存在");
        }
        try {
            tagDao.deleteById(id);
        }catch (Exception e){
            throw new UserException("删除标签失败");
        }
    }

    @Override
    public void update(TagDto tagDto) {
        if(tagDao.getTagById(tagDto.getId()) == null){
            throw new UserException("标签不存在");
        }else if(tagDao.getTagByName(tagDto.getName())!=null){
            throw new UserException("标签名称已存在");
        }
        try{
            tagDao.update(convertToTag(tagDto));
        }catch (Exception e){
            throw new UserException("标签更新失败");
        }
    }
    private TagDto convertToTagDto(Tag tag){
        TagDto tagDto = new TagDto();
        tagDto.setId(tag.getId());
        tagDto.setName(tag.getName());
        return tagDto;
    }
    private Tag convertToTag(TagDto tagDto){
        Tag tag = new Tag();
        tag.setId(tagDto.getId());
        tag.setName(tagDto.getName());
        return tag;
    }
}