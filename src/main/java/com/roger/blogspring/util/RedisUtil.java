package com.roger.blogspring.util;

import com.roger.blogspring.dto.article.ArticleDetailDto;
import com.roger.blogspring.entity.CacheCounter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.roger.blogspring.constant.CacheKeyPrefixEnum.*;

@Component
public class RedisUtil {
    @Autowired
    private RedisTemplate redisTemplate;

    private static final Logger LOGGER = LoggerFactory.getLogger(RedisUtil.class);

    @Autowired
    private RedisScript<Long> limitScript;

    @Autowired
    private RedisScript<Long> likeScript;

    /*
     // 在redis重新缓存新的动态数据期间，可能会出现新的 数据，所以在setDynamicData时，要考虑有数据的情况
     */
    public void setDynamicData(Long articleId, int viewCount, int likeCount, int commentCount) {
        if (redisTemplate.opsForValue().get(ARTICLE_VIEW_COUNT.getKey() + articleId) != null) {
            int newViewCount = (int) redisTemplate.opsForValue().get(ARTICLE_VIEW_COUNT.getKey() + articleId);
            redisTemplate.opsForValue().set(ARTICLE_VIEW_COUNT.getKey() + articleId, viewCount + newViewCount);
        } else {
            redisTemplate.opsForValue().set(ARTICLE_VIEW_COUNT.getKey() + articleId, viewCount);
        }
        if (redisTemplate.opsForValue().get(ARTICLE_COMMENT_COUNT.getKey() + articleId) != null) {
            int newCommentCount = (int) redisTemplate.opsForValue().get(ARTICLE_COMMENT_COUNT.getKey() + articleId);
            redisTemplate.opsForValue().set(ARTICLE_COMMENT_COUNT.getKey() + articleId, commentCount + newCommentCount);
        } else {
            redisTemplate.opsForValue().set(ARTICLE_COMMENT_COUNT.getKey() + articleId, commentCount);
        }
        if (redisTemplate.opsForValue().get(ARTICLE_LIKE_COUNT.getKey() + articleId) != null) {
            int newLikeCount = (int) redisTemplate.opsForValue().get(ARTICLE_LIKE_COUNT.getKey() + articleId);
            redisTemplate.opsForValue().set(ARTICLE_LIKE_COUNT.getKey() + articleId, likeCount + newLikeCount);
        } else {
            redisTemplate.opsForValue().set(ARTICLE_LIKE_COUNT.getKey() + articleId, likeCount);
        }
    }

    public void increment(String key, Long articleId) {
        redisTemplate.opsForValue().increment(key + articleId);
    }
    public Integer incrementAndGet(String key, Long articleId) {
        redisTemplate.opsForValue().increment(key + articleId);
        return (Integer) redisTemplate.opsForValue().get(key + articleId);
    }


    public void decrement(String key, Long articleId) {
        redisTemplate.opsForValue().decrement(key + articleId);
    }
    public Integer decrementAndGet(String key, Long articleId) {
        redisTemplate.opsForValue().decrement(key + articleId);
        return (Integer) redisTemplate.opsForValue().get(key + articleId);
    }

    public Integer getDynamicData(String key) {
        LOGGER.debug("redis get dynamic data ---key: {}",key);
        return (Integer) redisTemplate.opsForValue().get(key);
    }

    public void clearDynamicData(String key) {
        redisTemplate.delete(key);
    }

    public List<CacheCounter> getDynamicDataList(String key) {
        Set<String> sKeys = redisTemplate.opsForValue().getOperations().keys(key + "*");
        if (sKeys == null || sKeys.size() == 0) {
            return new ArrayList<>();
        }
        List<CacheCounter> result = new ArrayList<>();
        List<String> lKeys = new ArrayList<>(sKeys);
        List<Object> values = redisTemplate.opsForValue().multiGet(sKeys);
        if (values == null || values.size() == 0) {
            return new ArrayList<>();
        }
        for (int i = 0; i < lKeys.size(); i++) {
            String prefix = lKeys.get(i);
            Object value = values.get(i);
            if (value == null) {
                continue;
            }
            try {
                Long articleId = Long.parseLong(prefix.substring(key.length()));
                result.add(new CacheCounter(articleId, (Integer) value));
            } catch (NumberFormatException e) {
                LOGGER.error("解析 articleId 失败：{}, error={}", prefix, e.getMessage());
            } catch (Exception e) {
                LOGGER.error("处理动态数据缓存失败：{}, error={}", prefix, e.getMessage());
            }
        }
        LOGGER.debug("RedisUtil.getDynamicDataList: {}", result);
        return result;
    }


    public void setArticleDetail(ArticleDetailDto articleDetailDto) {
        redisTemplate.opsForValue().set(ARTICLE_DETAIL.getKey() + articleDetailDto.getId(), articleDetailDto, 1, TimeUnit.HOURS);
    }

    public ArticleDetailDto getArticleDetail(Long articleId) {
        return (ArticleDetailDto) redisTemplate.opsForValue().get(ARTICLE_DETAIL.getKey() + articleId);
    }

    public void setArticleHotRank(String rank, Long articleId, Double hot) {
        redisTemplate.opsForZSet().add(ARTICLE_HOT_RANK.getKey() + rank, articleId, hot);
    }

    public List<Long> getArticleHotRank(String rank, int topN) {
        Set<ZSetOperations.TypedTuple<Object>> tuples = redisTemplate.opsForZSet().reverseRangeWithScores(ARTICLE_HOT_RANK.getKey() + rank, 0, topN - 1);

        if (tuples == null || tuples.isEmpty()) {
            return new ArrayList();
        }
        // 提取文章 ID 列表
        return tuples.stream()
                .map(tuple -> Long.parseLong(tuple.getValue().toString()))
                .collect(Collectors.toList());

    }

    public boolean addArticleLike(Long userId, Long articleId) {
        if (!redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey() + articleId, userId)) {
            redisTemplate.opsForSet().add(ARTICLE_LIKE.getKey() + articleId, userId);
            return true;
        }
        return false;
    }

    public boolean removeArticleLike(Long userId, Long articleId) {
        if (redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey() + articleId, userId)) {
            redisTemplate.opsForSet().remove(ARTICLE_LIKE.getKey() + articleId, userId);
            return true;
        }
        return false;
    }

    public boolean isArticleLiked(Long userId, Long articleId) {
        return redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey() + articleId, userId);
    }


    public void expire(String key, int timeout) {
        redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    public Long executeRateLimit(RedisScript limitScript, List<String> keys, Integer max, Integer timeout) {
        // 确保 keys 不为 null 或空
        if (keys == null || keys.isEmpty()) {
            LOGGER.error("Lua 脚本的 keys 不能为空");
            return 0L;
        }

        // 确保 keys 中没有 null 元素
        for (String key : keys) {
            if (key == null) {
                LOGGER.error("Lua 脚本的 key 包含 null 元素");
                return 0L;
            }
        }

        // 确保参数不为 null
        if (max == null || timeout == null) {
            LOGGER.error("Lua 脚本的参数不能为 null, max={}, timeout={}", max, timeout);
            return 0L;
        }

        try {
            return (Long) redisTemplate.execute(limitScript, keys, max, timeout);
        } catch (Exception e) {
            LOGGER.error("执行 rate_limiter Lua 脚本失败：{}", e.getMessage());
            return 0L;
        }

    }

    public Long executeLikeToggle( String key1,String key2,Long userId,Integer isLiked) {
        try {
            return (Long) redisTemplate.execute(likeScript, Arrays.asList(key1,key2),userId,isLiked);
        } catch (Exception e) {
            LOGGER.error("执行 toggle_article_like Lua 脚本失败：{}", e.getMessage());
            return 0L;
        }
    }

}
