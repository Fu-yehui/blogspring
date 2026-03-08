package com.roger.blogspring.controller;

import com.roger.blogspring.annotation.RateLimit;
import com.roger.blogspring.dto.*;
import com.roger.blogspring.dto.article.*;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.service.ArticleService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @RateLimit(value=10,timeout = 60)
    @RequestMapping(value = "/list", consumes = "application/json",method = RequestMethod.POST)
    public Result<ListDto<ArticlePreviewDto>> list(@RequestBody @Validated ArticleQueryDto articleQueryDto) {
        System.out.println("article-list-params: "+articleQueryDto);
        return Result.success("查询文章列表成功！", ListDto.of(articleService.list(articleQueryDto),articleService.count(articleQueryDto)));
    }
    @RateLimit(value=10,timeout = 60)

    @RequestMapping(value  ="/detail/{id}",method = RequestMethod.GET)
    public Result<ArticleDetailDto> detail(@PathVariable Long id) {
        return Result.success("查询文章详情成功！",articleService.detail(id));
    }
    @RequestMapping(value = "/publish", consumes = "application/json",method = RequestMethod.POST)
    public Result publish(@RequestBody @Validated ArticlePublishDto articlePublishDto) {
        articleService.publish(articlePublishDto);
        return Result.success("文章发布成功！",null);
    }
    @RequestMapping(value = "/edit", produces = "application/json",method = RequestMethod.POST)
    public Result edit(@RequestBody @Validated ArticleEditDto articleEditDto) {
        articleService.edit(articleEditDto);
        return Result.success("文章修改成功！",null);
    }
    @RequestMapping(value  ="/delete/{id}",method = RequestMethod.GET)
    public Result delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.success("文章删除成功！",null);
    }

    @RequestMapping(value = "/hot",method = RequestMethod.GET)
    public Result<ListDto<ArticlePreviewDto>> hot(@RequestParam("rank")String rank,@RequestParam("topN")int topN) {
        List<ArticlePreviewDto> hots = articleService.hot(rank, topN);
        return Result.success("热门文章查询成功！",ListDto.of(hots,hots.size()));
    }

    @RequestMapping(value = "/like/{articleId}",method = RequestMethod.GET)
    @RateLimit(value = 5,timeout = 60)
    public Result<Integer> like(@PathVariable("articleId") Long articleId) {
        Long userId = ((User)SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();

        return Result.success("点赞成功！",articleService.like(userId,articleId));
    }
    @RequestMapping(value = "/cancelLike/{articleId}",method = RequestMethod.DELETE)
    @RateLimit(value = 5,timeout = 60)
    public Result<Integer> cancelLike(@PathVariable("articleId") Long articleId) {
        Long userId = ((User)SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();

        return Result.success("取消点赞成功！",articleService.cancelLike(userId,articleId));
    }
    @RequestMapping(value = "/toggleLike",method = RequestMethod.POST)
    @RateLimit(value = 5,timeout = 60)
    public Result<ArticleLikeDto> toggleLike(@RequestBody @Validated ArticleLikeDto articleLikeDto) {
        Long userId = ((User)SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();
        String message  = articleLikeDto.getIsLiked() ? "取消点赞成功！" : "点赞成功！";
        articleLikeDto.setUserId(userId);
        return Result.success(message,articleService.toggleLike(articleLikeDto));
    }
    @RequestMapping(value = "/isLiked/{articleId}",method = RequestMethod.GET)
    public Result<Boolean> getLikeStatus(@PathVariable("articleId")Long articleId) {
        Long userId = ((User)SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();
        return Result.success("查询成功！", articleService.isLiked(userId,articleId));
    }


    @RequestMapping(value = "/viewCount/{articleId}",method = RequestMethod.GET)
    public Result<Integer> viewCount(@PathVariable("articleId")Long articleId) {
        return Result.success("查询成功！", articleService.getViewCount(articleId));
    }

    @RequestMapping(value = "/dynamicData/{articleId}",method = RequestMethod.GET)
    public Result<DynamicDataDto> dynamicData(@PathVariable("articleId")Long articleId) {
        return Result.success("查询成功！", articleService.getDynamicData(articleId));
    }
}
