package com.roger.blogspring.service.impl;

import com.roger.blogspring.constant.ErrorCode;
import com.roger.blogspring.constant.ImagePath;
import com.roger.blogspring.dao.*;
import com.roger.blogspring.dto.article.*;
import com.roger.blogspring.entity.Article;
import com.roger.blogspring.entity.ArticleQueryCondition;
import com.roger.blogspring.entity.CacheCounter;
import com.roger.blogspring.exception.UserException;
import com.roger.blogspring.service.ArticleService;
import com.roger.blogspring.util.DateUtil;
import com.roger.blogspring.util.ImageUtil;
import com.roger.blogspring.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private CommentDao commentDao;
    @Autowired
    private CategoryDao categoryDao;
    @Autowired
    private TagDao tagDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private RedisUtil redisUtil;
    // 热度计算权重系数
    private static final double VIEW_WEIGHT = 0.3;      // 浏览量权重
    private static final double LIKE_WEIGHT = 0.5;      // 点赞数权重
    private static final double COMMENT_WEIGHT = 0.2;   // 评论数权重
    private static final double MAX_HOT_SCORE = 100000.0; // 最大热度分


    @Override
    public List<ArticlePreviewDto> list(ArticleQueryDto articleQueryDto) {
        validateQueryParam(articleQueryDto);
        ArticleQueryCondition articleQueryCondition = convertToCondition(articleQueryDto);
        List<Article> articles = articleDao.queryPreview(articleQueryCondition);
        if (articles != null && articles.size() != 0) {
            return articles.stream()
                    .map(this::convertToPreviewDto)
                    .collect(Collectors.toList());
        }
        return null;
    }

    @Override
    public int count(ArticleQueryDto articleQueryDto) {
        validateQueryParam(articleQueryDto);
        ArticleQueryCondition articleQueryCondition = convertToCondition(articleQueryDto);
        return articleDao.count(articleQueryCondition);
    }


    @Override
//    @Cacheable(cacheNames = "article_detail", key = "#id")
    public ArticleDetailDto detail(Long id) {
        ArticleDetailDto articleDto = redisUtil.getArticleDetail(id);
        if (articleDto == null) {
            Article article = articleDao.queryById(id);
            if (article != null) {
                articleDto = convertToDetailDto(article);
                redisUtil.setArticleDetail(articleDto);
            } else {
                throw new UserException(ErrorCode.ARTICLE_NOT_FOUND);
            }
        }
        // 新增浏览量在cache中保存，定时任务刷入数据库中
        redisUtil.viewIncrement(id);
        updateArticleHotScore(id);
        return articleDto;
    }

    @Override
    @Transactional
    public void publish(ArticlePublishDto articlePublishDto) {
        List<Long> tagIds = articlePublishDto.getTagIds();
        Article article = convertToArticle(articlePublishDto);

        articleDao.insert(article);
        System.out.println("article publish is success,article.id is " + article.getId());
        for (Long tagId : tagIds) {
            tagDao.insertArticleTag(article.getId(), tagId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = "article_detail", key = "#articleEditDto.id")
    public void edit(ArticleEditDto articleEditDto) {
        validateArticleIsExist(articleEditDto.getId());
        articleDao.update(convertToArticle(articleEditDto));
        tagDao.deleteAllByArticleId(articleEditDto.getId());
        for (Long tagId : articleEditDto.getTagIds()) {
            tagDao.insertArticleTag(articleEditDto.getId(), tagId);
        }
    }

    @Override
    @CacheEvict(cacheNames = "article_detail", key = "#id")
    public void delete(Long id) {
        validateArticleIsExist(id);
        articleDao.deleteById(id);
    }

    @Override
    public void syncViewCount() {
        List<CacheCounter> lists = redisUtil.getViewIncrement();
        lists.stream().forEach(cacheCounter -> articleDao.incrementViewCount(cacheCounter.getId(), cacheCounter.getViewIncrement()));
        redisUtil.clearViewIncrement();
    }

    @Override
    public List<ArticlePreviewDto> hot(String rank,int topN) {
        List<Long> articleIds = redisUtil.getArticleHotRank(rank,topN);
        if(articleIds == null || articleIds.size()==0){
            return new ArrayList<>();
        }else{
            List<Article> articles = articleDao.queryByIds(articleIds);
            return articles.stream().map(this::convertToPreviewDto).collect(Collectors.toList());
        }
    }

    @Override
    public void like(ArticleLikeDto articleLikeDto) {
        if(articleLikeDto.getArticleId() == null || articleLikeDto.getUserId() == null || articleLikeDto.getIsLiked() == null){
            throw new UserException(ErrorCode.BAD_REQUEST);
        }
        if(articleLikeDto.getIsLiked()){
            redisUtil.removeArticleLike(articleLikeDto.getArticleId(), articleLikeDto.getUserId());
            redisUtil.decrementArticleLikeCount(articleLikeDto.getArticleId());
        }else{
            if(!redisUtil.addArticleLike(articleLikeDto.getArticleId(), articleLikeDto.getUserId())){
                throw new UserException(ErrorCode.REPEAT_LIKE);
            }
            redisUtil.incrementArticleLikeCount(articleLikeDto.getArticleId());
        }
        updateArticleHotScore(articleLikeDto.getArticleId());
    }

    @Override
    public Boolean isLiked(Long userId, Long articleId) {
        return redisUtil.isArticleLiked(articleId,userId);
    }

    @Override
    public void syncLikeCount() {
        List<CacheCounter> lists = redisUtil.getLikeIncrement();
        lists.stream().forEach(cacheCounter -> articleDao.incrementLikeCount(cacheCounter.getId(),cacheCounter.getViewIncrement()));
        redisUtil.clearLikeIncrement();
    }

    public void updateArticleHotScore(Long articleId){
        Article article = articleDao.queryById(articleId);
        if(article == null){
            return;
        }
        redisUtil.setArticleHotRank("day",articleId,calculateHotScore(article));
    }
    /**
     * 计算热度分数
     */
    private double calculateHotScore(Article article) {
        if (article == null || article.getCreatedTime() == null) {
            return 0.0;
        }

        int viewCount = article.getViewCount() != null ? article.getViewCount() : 0;
        int likeCount = article.getLikeCount() != null ? article.getLikeCount() : 0;
        int commentCount = article.getCommentCount() != null ? article.getCommentCount() : 0;

        double baseScore = viewCount * VIEW_WEIGHT
                + likeCount * LIKE_WEIGHT
                + commentCount * COMMENT_WEIGHT;

        long daysSincePublished =
                (System.currentTimeMillis() - article.getCreatedTime().getTime()) / (1000 * 3600 * 24);
        daysSincePublished = Math.max(0, daysSincePublished);

        double timeDecay = 1.0 / Math.log10(daysSincePublished + 2);
        double hotScore = baseScore * timeDecay;

        hotScore = Math.max(0.0, hotScore);
        hotScore = Math.min(hotScore, MAX_HOT_SCORE);

        if (Double.isNaN(hotScore) || Double.isInfinite(hotScore)) {
            System.err.println("警告：计算出无效的热度分数：" + hotScore +
                    ", articleId=" + article.getId());
            return 0.0;
        }

        return hotScore;
    }

    private Article convertToArticle(ArticleEditDto articleEditDto) {
        Article article = new Article();
        article.setId(articleEditDto.getId());
        article.setTitle(articleEditDto.getTitle());
        article.setContent(articleEditDto.getContent());
        if (articleEditDto.getSummary() == null || articleEditDto.getSummary().isEmpty()) {
            article.setSummary(articleEditDto.getContent().substring(0, 100));
        } else {
            article.setSummary(articleEditDto.getSummary());
        }
        if (articleEditDto.getCoverImage() != null && !articleEditDto.getCoverImage().isEmpty()) {
            // 删除原图片
            ImageUtil.delete(articleDao.getCoverImageById(articleEditDto.getId()), ImagePath.ARTICLE_COVER_IMAGE);
            article.setCoverImage(ImageUtil.upload(articleEditDto.getCoverImage(), ImagePath.ARTICLE_COVER_IMAGE));
        } else {
            article.setCoverImage("");
        }
        article.setUserId(articleEditDto.getUserId());
        article.setCategoryId(articleEditDto.getCategoryId());
        article.setCreatedTime(new Date());
        article.setUpdatedTime(new Date());
        return article;
    }

    private Article convertToArticle(ArticlePublishDto articlePublishDto) {
        Article article = new Article();
        article.setTitle(articlePublishDto.getTitle());
        article.setContent(articlePublishDto.getContent());
        if (articlePublishDto.getSummary() == null || articlePublishDto.getSummary().isEmpty()) {
            if (articlePublishDto.getContent().length() > 50) {
                article.setSummary(articlePublishDto.getContent().substring(0, 20));
            } else {
                article.setSummary(articlePublishDto.getContent());
            }
        } else {
            article.setSummary(articlePublishDto.getSummary());
        }
        if (articlePublishDto.getCoverImage() != null && !articlePublishDto.getCoverImage().isEmpty()) {
            article.setCoverImage(ImageUtil.upload(articlePublishDto.getCoverImage(), ImagePath.ARTICLE_COVER_IMAGE));
        }
        article.setUserId(articlePublishDto.getUserId());
        article.setCategoryId(articlePublishDto.getCategoryId());
        article.setStatus(articlePublishDto.getStatus());
        article.setCoverImage(articlePublishDto.getCoverImage());
        article.setCreatedTime(new Date());
        article.setUpdatedTime(new Date());
        return article;
    }

    private ArticleQueryCondition convertToCondition(ArticleQueryDto articleQueryDto) {
        System.out.println("articleQueryDto = " + articleQueryDto);
        String sortByClause = " order by ";
        boolean flag = false;
        if (articleQueryDto.isSortByDate()) {
            sortByClause += " created_time , ";
            flag = true;
        }
        if (articleQueryDto.isSortByViews()) {
            sortByClause += " view_count ,";
            flag = true;
        }
        if (articleQueryDto.isSortByLikes()) {
            sortByClause += " like_count ";
            flag = true;
        }
//        if (articleQueryDto.isSortByComments()) {
//            sortByClause += " comments ";
//            flag = true;
//        }
        if (!flag) {
            sortByClause += " created_time ";
        }

        if (sortByClause.trim().endsWith(",")) {
            sortByClause = sortByClause.substring(0, sortByClause.lastIndexOf(","));
        }

        if (articleQueryDto.isSortByDesc()) {
            sortByClause += " desc ";
        } else {
            sortByClause += " asc ";
        }
        ArticleQueryCondition condition = new ArticleQueryCondition();
        condition.setOrderByClause(sortByClause);
        if (articleQueryDto.getKeyword() == null || articleQueryDto.getKeyword().trim().equals("")) {
            condition.setKeyword("%");
        } else {
            condition.setKeyword(articleQueryDto.getKeyword());
        }
        condition.setCategoryId(articleQueryDto.getCategoryId());
        condition.setTagIds(articleQueryDto.getTagIds());
        int limit = articleQueryDto.getPageSize() == 0 ? 10 : articleQueryDto.getPageSize();
        int offset = articleQueryDto.getPageNum() > 0 ? (articleQueryDto.getPageNum() - 1) * limit : 0;
        condition.setLimit(limit);
        condition.setOffset(offset);
        System.out.println("query params: " + condition.toString());
        return condition;
    }

    private void validateQueryParam(ArticleQueryDto articleQueryDto) {
        String keyword = articleQueryDto.getKeyword();
        if (keyword == null || keyword.trim().equals("")) {
            articleQueryDto.setKeyword(null);
            return;
        } else {
            if (keyword.length() > 100) {
                throw new UserException("搜索关键词过长!");
            }
        }
        String sanitizedKeyword = keyword.replaceAll("[<>\"'%;()&+]", "");
        if (!sanitizedKeyword.equals(keyword)) {
            throw new UserException("搜索关键词包含非法字符!");
        }
        articleQueryDto.setKeyword(sanitizedKeyword);
    }

    private void validateArticleIsExist(Long id) {
        if (id == null) {
            throw new UserException("文章id不能为空!");
        }
        if (articleDao.queryById(id) == null)
            throw new UserException("文章不存在!");
    }

    private ArticlePreviewDto convertToPreviewDto(Article article) {
        ArticlePreviewDto articlePreviewDto = new ArticlePreviewDto();
        articlePreviewDto.setId(article.getId());
        articlePreviewDto.setTitle(article.getTitle());
        articlePreviewDto.setSummary(article.getSummary());
        articlePreviewDto.setCreatedTime(DateUtil.format(article.getCreatedTime()));
        articlePreviewDto.setUpdatedTime(DateUtil.format(article.getUpdatedTime()));
        articlePreviewDto.setViewCount(article.getViewCount());
        articlePreviewDto.setLikeCount(article.getLikeCount());
        String category = categoryDao.queryByArticleId(article.getId());
        List<String> tags = tagDao.queryByArticleId(article.getId());
        articlePreviewDto.setCategory(category);
        articlePreviewDto.setTags(tags);
//        int commentCount = commentDao.queryCountByArticleId(article.getId());
        articlePreviewDto.setCommentCount(article.getCommentCount());
        articlePreviewDto.setUsername(userDao.getUserById(article.getUserId()).getUsername());
        return articlePreviewDto;
    }

    private ArticleDetailDto convertToDetailDto(Article article) {
        ArticleDetailDto articleDetailDto = new ArticleDetailDto();
        articleDetailDto.setId(article.getId());
        articleDetailDto.setTitle(article.getTitle());
        articleDetailDto.setSummary(article.getSummary());
        articleDetailDto.setContent(article.getContent());
        if (article.getCoverImage() != null && !article.getCoverImage().isEmpty()) {
            articleDetailDto.setCoverImage(ImageUtil.getBase64(article.getCoverImage(), ImagePath.ARTICLE_COVER_IMAGE));
        }
        articleDetailDto.setCreatedTime(DateUtil.format(article.getCreatedTime()));
        articleDetailDto.setUpdatedTime(DateUtil.format(article.getUpdatedTime()));
        articleDetailDto.setViewCount(article.getViewCount());
        articleDetailDto.setLikeCount(article.getLikeCount());
        String category = categoryDao.queryByArticleId(article.getId());
        List<String> tags = tagDao.queryByArticleId(article.getId());
        articleDetailDto.setCategoryName(category);
        articleDetailDto.setCategoryId(article.getCategoryId());
        articleDetailDto.setTagNames(tags);
        articleDetailDto.setCommentCount(article.getCommentCount());
        articleDetailDto.setUsername(userDao.getUserById(article.getUserId()).getUsername());
        return articleDetailDto;
    }
}