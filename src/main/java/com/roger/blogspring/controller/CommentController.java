package com.roger.blogspring.controller;

import com.roger.blogspring.dto.ListDto;
import com.roger.blogspring.dto.Result;
import com.roger.blogspring.dto.comment.CommentDto;
import com.roger.blogspring.dto.comment.CommentQueryDto;
import com.roger.blogspring.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;


    @RequestMapping(value = "/list", method = RequestMethod.POST,consumes = "application/json")
    public Result<ListDto<CommentDto>> list(@RequestBody CommentQueryDto commentQueryDto) {
        return Result.success("评论查询成功！", ListDto.of(commentService.queryRootCommentsByArticleId(commentQueryDto), commentService.countRootCommentsByArticleId(commentQueryDto.getArticleId())));
    }


}