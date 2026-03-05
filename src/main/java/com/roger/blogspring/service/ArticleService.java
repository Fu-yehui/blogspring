package com.roger.blogspring.service;

import com.roger.blogspring.dto.ListDto;
import com.roger.blogspring.dto.article.*;

import java.util.List;

public interface ArticleService {

    public List<ArticlePreviewDto> list(ArticleQueryDto articleQueryDto);

    public int count(ArticleQueryDto articleQueryDto);

    public ArticleDetailDto detail(Long id);

    public void publish(ArticlePublishDto articlePublishDto);

    public void edit(ArticleEditDto articleEditDto);

    public void delete(Long id);

    public void syncViewCount();

    public List<ArticlePreviewDto> hot(String rank,int topN) ;

    public void like(ArticleLikeDto articleLikeDto);
    public Boolean isLiked(Long userId,Long articleId);

    public void syncLikeCount();
    
}