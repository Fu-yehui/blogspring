package com.roger.blogspring.service.impl;

import com.roger.blogspring.constant.CacheKeyPrefixEnum;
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
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.roger.blogspring.constant.CacheKeyPrefixEnum.*;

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
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    private static final Logger LOGGER = LoggerFactory.getLogger(ArticleServiceImpl.class);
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


    /* 将article数据分为 静态数据/动态数据：
    1.标题，内容，摘要等等为静态数据，存放缓存中，1h过期
     2.浏览量，点赞量，评论量等等为动态数据，存放redis中，每隔5分钟定时任务刷入数据库中
     每次读取都需要分开读取静态和动态数据，这样方便对动态数据进行更新
    */
    @Override
//    @Cacheable(cacheNames = "article_detail", key = "#id")
    public ArticleDetailDto detail(Long id) {
        ArticleDetailDto articleDto = redisUtil.getArticleDetail(id);
        Article article;
        if (articleDto == null) {
            // 静态数据已过期或者第一次查询,
            // 执行将缓存中的动态数据存入数据库,防止出现缓存数据丢失
            refreshDynamicData(id);
            // 在redis重新缓存新的动态数据期间，可能会出现新的 数据，所以在setDynamicData时，要考虑有数据的情况
            article = articleDao.queryById(id);
            if (article != null) {
                articleDto = convertToDetailDto(article);
                redisUtil.setArticleDetail(articleDto);

                int viewCount = articleDto.getViewCount();
                int likeCount = articleDto.getLikeCount();
                int commentCount = articleDto.getCommentCount();
                redisUtil.setDynamicData(id, viewCount, likeCount, commentCount);
            } else {
                throw new UserException(ErrorCode.ARTICLE_NOT_FOUND);
            }
        }
        // 新增浏览量在cache中保存，定时任务刷入数据库中
        redisUtil.increment(ARTICLE_VIEW_COUNT.getKey(), id);
        updateArticleHotScore(id);
        return articleDto;
    }

    private void refreshDynamicData(Long id) {
        Integer viewCount = redisUtil.getDynamicData(ARTICLE_VIEW_COUNT.getKey() + id);
        Integer likeCount = redisUtil.getDynamicData(ARTICLE_LIKE_COUNT.getKey() + id);
        Integer commentCount = redisUtil.getDynamicData(ARTICLE_COMMENT_COUNT.getKey() + id);
        try {
            if (viewCount != null) {
                articleDao.updateViewCount(id, viewCount);
                redisUtil.clearDynamicData(ARTICLE_VIEW_COUNT.getKey() + id);
            }
        } catch (Exception e) {
            System.err.println("刷新viewCount失败，articleId: " + id + " viewCount: " + viewCount + " error: " + e.getMessage());
        }
        try {
            if (likeCount != null) {
                articleDao.updateLikeCount(id, likeCount);
                redisUtil.clearDynamicData(ARTICLE_LIKE_COUNT.getKey() + id);
            }
        } catch (Exception e) {
            System.err.println("刷新likeCount失败，articleId: " + id + " likeCount: " + likeCount + " error: " + e.getMessage());

        }
        try {
            if (commentCount != null) {
                articleDao.updateCommentCount(id, commentCount);
                redisUtil.clearDynamicData(ARTICLE_COMMENT_COUNT.getKey() + id);
            }
        } catch (Exception e) {
            System.err.println("刷新commentCount失败，articleId: " + id + " commentCount: " + commentCount + " error: " + e.getMessage());
        }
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

//    @Override
//    public void syncViewCount() {
//        List<CacheCounter> lists = redisUtil.getViewIncrement();
//        lists.stream().forEach(cacheCounter -> articleDao.incrementViewCount(cacheCounter.getId(), cacheCounter.getCount()));
//        redisUtil.clearViewIncrement();
//    }

    @Override
    public List<ArticlePreviewDto> hot(String rank, int topN) {
        List<Long> articleIds = redisUtil.getArticleHotRank(rank, topN);
        if (articleIds == null || articleIds.size() == 0) {
            return new ArrayList<>();
        } else {
            List<Article> articles = articleDao.queryByIds(articleIds);
            return articles.stream().map(this::convertToPreviewDto).collect(Collectors.toList());
        }
    }

    @Override
    public Integer like(Long userId, Long articleId) {
        if (redisUtil.isArticleLiked(userId, articleId)) {
            throw new UserException(ErrorCode.REPEAT_LIKE);
        }
        redisUtil.addArticleLike(userId, articleId);
        Integer likeCount = redisUtil.incrementAndGet(ARTICLE_LIKE_COUNT.getKey(), articleId);
        updateArticleHotScore(articleId);
        return likeCount;
    }

    @Override
    public Integer cancelLike(Long userId, Long articleId) {
        if (redisUtil.isArticleLiked(userId, articleId)) {
            redisUtil.removeArticleLike(userId, articleId);
            Integer likeCount = redisUtil.decrementAndGet(ARTICLE_LIKE_COUNT.getKey(), articleId);
            updateArticleHotScore(articleId);
            return likeCount;
        }
        throw new UserException(ErrorCode.NOT_CANCEL_LIKE);
    }

    @Override
    public Boolean isLiked(Long userId, Long articleId) {
        return redisUtil.isArticleLiked(userId, articleId);
    }

//    @Override
//    public void syncLikeCount() {
//        List<CacheCounter> lists = redisUtil.getLikeIncrement();
//        lists.stream().forEach(cacheCounter -> articleDao.incrementLikeCount(cacheCounter.getId(), cacheCounter.getCount()));
//        redisUtil.clearLikeIncrement();
//    }

    @Override
    public void syncDynamicDataToDB() {
        List<CacheCounter> lists = redisUtil.getDynamicDataList(ARTICLE_VIEW_COUNT.getKey());
        if (lists != null && lists.size() > 0) {
            articleDao.batchUpdateViewCount(lists);
        }
        lists = redisUtil.getDynamicDataList(ARTICLE_COMMENT_COUNT.getKey());
        if (lists != null && lists.size() > 0) {
            articleDao.batchUpdateCommentCount(lists);
        }
        lists = redisUtil.getDynamicDataList(ARTICLE_LIKE_COUNT.getKey());
        if (lists != null && lists.size() > 0) {
            articleDao.batchUpdateLikeCount(lists);
        }
    }

    @Override
    public void syncDynamicDataToDBByBatchExecutor() {
        List<CacheCounter> lists = redisUtil.getDynamicDataList(ARTICLE_VIEW_COUNT.getKey());
        batch(ARTICLE_VIEW_COUNT, lists);

        lists = redisUtil.getDynamicDataList(ARTICLE_COMMENT_COUNT.getKey());
        batch(ARTICLE_COMMENT_COUNT, lists);

        lists = redisUtil.getDynamicDataList(ARTICLE_LIKE_COUNT.getKey());
        batch(ARTICLE_LIKE_COUNT, lists);
    }

    private void batch(CacheKeyPrefixEnum key, List<CacheCounter> list) {
        if (list == null || list.size() == 0) {
            return;
        }
        try (SqlSession sqlSession = sqlSessionFactory.openSession(ExecutorType.BATCH)) {
            ArticleDao articleDao = sqlSession.getMapper(ArticleDao.class);
            switch (key) {
                case ARTICLE_VIEW_COUNT: {
                    for (CacheCounter cacheCounter : list) {
                        articleDao.updateViewCount(cacheCounter.getId(), cacheCounter.getCount());
                    }
                    break;
                }
                case ARTICLE_COMMENT_COUNT: {
                    for (CacheCounter cacheCounter : list) {
                        articleDao.updateCommentCount(cacheCounter.getId(), cacheCounter.getCount());
                    }
                    break;
                }
                case ARTICLE_LIKE_COUNT: {
                    for (CacheCounter cacheCounter : list) {
                        articleDao.updateLikeCount(cacheCounter.getId(), cacheCounter.getCount());
                    }
                    break;
                }
            }
            sqlSession.commit();

        } catch (Exception e) {
            System.err.println("批量同步 " + key.getDesc() + " 失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Integer getViewCount(Long articleId) {
        return redisUtil.getDynamicData(ARTICLE_VIEW_COUNT.getKey() + articleId);
    }

    @Override
    public ArticleLikeDto toggleLike(ArticleLikeDto articleLikeDto) {
        Long result = redisUtil.executeLikeToggle(ARTICLE_LIKE_COUNT.getKey() + articleLikeDto.getArticleId(), ARTICLE_LIKE.getKey() + articleLikeDto.getArticleId(), articleLikeDto.getUserId(), articleLikeDto.getIsLiked() ? 1 : 0);
        if (result == 1L) {
            articleLikeDto.setIsLiked(false);
        } else if (result == 2L) {
            articleLikeDto.setIsLiked(true);
        } else {
            LOGGER.warn("点赞操作失败: {}", articleLikeDto);
            if (articleLikeDto.getIsLiked()) {
                throw new UserException(ErrorCode.NOT_CANCEL_LIKE);
            } else {
                throw new UserException(ErrorCode.REPEAT_LIKE);
            }
        }
        updateArticleHotScore(articleLikeDto.getArticleId());
        articleLikeDto.setLikeCount(redisUtil.getDynamicData(ARTICLE_LIKE_COUNT.getKey() + articleLikeDto.getArticleId()));
        return articleLikeDto;
    }

    @Override
    public DynamicDataDto getDynamicData(Long articleId) {
        DynamicDataDto dynamicDataDto = new DynamicDataDto();
        Integer likeCount = redisUtil.getDynamicData(ARTICLE_LIKE_COUNT.getKey() + articleId);
        Integer viewCount = redisUtil.getDynamicData(ARTICLE_VIEW_COUNT.getKey() + articleId);
        Integer commentCount = redisUtil.getDynamicData(ARTICLE_COMMENT_COUNT.getKey() + articleId);
        dynamicDataDto.setLikeCount(likeCount == null ? 0 : likeCount);
        dynamicDataDto.setViewCount(viewCount == null ? 0 : viewCount);
        dynamicDataDto.setCommentCount(commentCount == null ? 0 : commentCount);
        LOGGER.debug("articleId: {} --dynamicData: {}", articleId,dynamicDataDto);
        return dynamicDataDto;

    }

    public void updateArticleHotScore(Long articleId) {
        Article article = articleDao.queryById(articleId);
        if (article == null) {
            return;
        }
        redisUtil.setArticleHotRank("day", articleId, calculateHotScore(article));
    }

    /**
     * 计算热度分数
     */
    private double calculateHotScore(Article article) {
        if (article == null || article.getCreatedTime() == null) {
            return 0.0;
        }

//        int viewCount = article.getViewCount() != null ? article.getViewCount() : 0;
//        int likeCount = article.getLikeCount() != null ? article.getLikeCount() : 0;
//        int commentCount = article.getCommentCount() != null ? article.getCommentCount() : 0;

        Integer viewCount = redisUtil.getDynamicData(ARTICLE_VIEW_COUNT.getKey() + article.getId());
        viewCount = viewCount != null ? viewCount : 0;
        Integer likeCount = redisUtil.getDynamicData(ARTICLE_LIKE_COUNT.getKey() + article.getId());
        likeCount = likeCount != null ? likeCount : 0;
        Integer commentCount = redisUtil.getDynamicData(ARTICLE_COMMENT_COUNT.getKey() + article.getId());
        commentCount = commentCount != null ? commentCount : 0;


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