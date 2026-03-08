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

//    public void syncViewCount();

    public List<ArticlePreviewDto> hot(String rank,int topN) ;

    public Integer like(Long userId,Long articleId);
    public Integer cancelLike(Long userId,Long articleId);

    public Boolean isLiked(Long userId,Long articleId);

//    public void syncLikeCount();
    public void syncDynamicDataToDB();

    public void syncDynamicDataToDBByBatchExecutor();

    public Integer getViewCount(Long articleId);

    public ArticleLikeDto toggleLike(ArticleLikeDto articleLikeDto);

    public DynamicDataDto getDynamicData(Long articleId);

}