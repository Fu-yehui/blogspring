package com.roger.blogspring.util;

import com.roger.blogspring.dto.article.ArticleDetailDto;
import com.roger.blogspring.entity.CacheCounter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.roger.blogspring.constant.CachaKeyPrefixEnum.*;

@Component
public class RedisUtil {
    @Autowired
    private RedisTemplate redisTemplate;

    public void viewIncrement(Long articleId) {
        redisTemplate.opsForValue().increment(ARTICLE_VIEW_INCREMENT.getKey() + articleId);
    }

    public List<CacheCounter> getViewIncrement() {
        Set<String> viewIncrementPrefix = redisTemplate.opsForValue().getOperations().keys(ARTICLE_VIEW_INCREMENT.getKey() + "*");
        if (viewIncrementPrefix == null || viewIncrementPrefix.size() == 0) {
            return new ArrayList<>();
        }
        List<CacheCounter> result = new ArrayList<>();
        List<String> prefixes = new ArrayList<>(viewIncrementPrefix);
        List<Object> values = redisTemplate.opsForValue().multiGet(viewIncrementPrefix);
        if (values == null || values.size() == 0) {
            return new ArrayList<>();
        }
        for (int i = 0; i < prefixes.size(); i++) {
            String prefix = prefixes.get(i);
            Object value = values.get(i);
            if (value == null) {
                continue;
            }
            try {
                Long articleId = Long.parseLong(prefix.substring(ARTICLE_VIEW_INCREMENT.getKey().length()));
                result.add(new CacheCounter(articleId, (Integer) value));
            } catch (NumberFormatException e) {
                System.err.println("解析 articleId 失败：" + prefix + ", error=" + e.getMessage());
            } catch (Exception e) {
                System.err.println("处理缓存增量失败：" + prefix + ", error=" + e.getMessage());
            }
        }
        System.out.println("RedisUtil.getViewIncrement: " + result);
        return result;
    }

    public void clearViewIncrement() {
        Set<String> viewIncrementPrefix = redisTemplate.opsForValue().getOperations().keys(ARTICLE_VIEW_INCREMENT.getKey() + "*");
        redisTemplate.delete(viewIncrementPrefix);
    }

    public void setArticleDetail(ArticleDetailDto articleDetailDto) {
        redisTemplate.opsForValue().set(ARTICLE_DETAIL.getKey() + articleDetailDto.getId(), articleDetailDto, 1, TimeUnit.HOURS);
    }

    public ArticleDetailDto getArticleDetail(Long articleId) {
        return (ArticleDetailDto) redisTemplate.opsForValue().get(ARTICLE_DETAIL.getKey() + articleId);
    }

    public void setArticleHotRank(String rank,Long articleId, Double hot) {
        redisTemplate.opsForZSet().add(ARTICLE_HOT_RANK.getKey()+rank, articleId, hot);
    }

    public List<Long> getArticleHotRank(String rank,int topN) {
        Set<ZSetOperations.TypedTuple<Object>> tuples = redisTemplate.opsForZSet().reverseRangeWithScores(ARTICLE_HOT_RANK.getKey()+rank, 0, topN - 1);

        if(tuples ==null || tuples.isEmpty()){
            return new ArrayList();
        }
        // 提取文章 ID 列表
       return  tuples.stream()
                .map(tuple -> Long.parseLong(tuple.getValue().toString()))
                .collect(Collectors.toList());

    }

    public boolean addArticleLike(Long articleId,Long userId) {
        if(!redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey()+articleId,userId)){
            redisTemplate.opsForSet().add(ARTICLE_LIKE.getKey()+articleId,userId);
            return true;
        }
        return false;
    }
    public boolean removeArticleLike(Long articleId,Long userId) {
        if(redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey()+articleId,userId)){
            redisTemplate.opsForSet().remove(ARTICLE_LIKE.getKey()+articleId,userId);
            return true;
        }
        return false;
    }
    public boolean isArticleLiked(Long articleId,Long userId) {
        return redisTemplate.opsForSet().isMember(ARTICLE_LIKE.getKey()+articleId,userId);
    }
    public void incrementArticleLikeCount(Long articleId){
        redisTemplate.opsForValue().increment(ARTICLE_LIKE_INCREMENT.getKey()+articleId);
    }
    public void decrementArticleLikeCount(Long articleId){
        redisTemplate.opsForValue().decrement(ARTICLE_LIKE_INCREMENT.getKey()+articleId);
    }
    public List<CacheCounter> getLikeIncrement() {
        Set<String> likeIncrementPrefix = redisTemplate.opsForValue().getOperations().keys(ARTICLE_LIKE_INCREMENT.getKey() + "*");
        if (likeIncrementPrefix == null || likeIncrementPrefix.size() == 0) {
            return new ArrayList<>();
        }
        List<CacheCounter> result = new ArrayList<>();
        List<String> prefixes = new ArrayList<>(likeIncrementPrefix);
        List<Object> values = redisTemplate.opsForValue().multiGet(likeIncrementPrefix);
        if (values == null || values.size() == 0) {
            return new ArrayList<>();
        }
        for (int i = 0; i < prefixes.size(); i++) {
            String prefix = prefixes.get(i);
            Object value = values.get(i);
            if (value == null) {
                continue;
            }
            try {
                Long articleId = Long.parseLong(prefix.substring(ARTICLE_LIKE_INCREMENT.getKey().length()));
                result.add(new CacheCounter(articleId, (Integer) value));
            } catch (NumberFormatException e) {
                System.err.println("解析 articleId 失败：" + prefix + ", error=" + e.getMessage());
            } catch (Exception e) {
                System.err.println("处理缓存增量失败：" + prefix + ", error=" + e.getMessage());
            }
        }
        System.out.println("RedisUtil.getLikeIncrement: " + result);
        return result;
    }

    public void clearLikeIncrement() {
        Set<String> likeIncrementPrefix = redisTemplate.opsForValue().getOperations().keys(ARTICLE_LIKE_INCREMENT.getKey() + "*");
        redisTemplate.delete(likeIncrementPrefix);
    }

    public Long increment(String key){
        return redisTemplate.opsForValue().increment(key);
    }
    public void expire(String key, int timeout){
        redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    public Long executeRateLimit(RedisScript limitScript,List<String> keys,Integer max,Integer timeout){
        // 确保 keys 不为 null 或空
        if (keys == null || keys.isEmpty()) {
            System.err.println("错误：Lua 脚本的 keys 不能为空");
            return 0L;
        }

        // 确保 keys 中没有 null 元素
        for (String key : keys) {
            if (key == null) {
                System.err.println("错误：Lua 脚本的 key 包含 null 元素");
                return 0L;
            }
        }

        // 确保参数不为 null
        if (max == null || timeout == null) {
            System.err.println("错误：Lua 脚本的参数不能为 null, max=" + max + ", timeout=" + timeout);
            return 0L;
        }

        try {
            return (Long) redisTemplate.execute(limitScript, keys, max, timeout);
        }catch (Exception e){
            System.err.println("执行 Lua 脚本失败：" + e.getMessage());
            e.printStackTrace();
            return 0L;
        }

    }

}
