-- toggle_article_like.lua
-- 功能：原子性地进行点赞状态查询后修改
-- KEYS[1]: 点赞计数的key
-- KEYS[2]: 点赞用户集合key
-- ARGV[1]: 点赞用户id
-- ARGV[2]: 当前的点赞状态(1:已点赞 0:未点赞)


local key1 = KEYS[1]
local key2 = KEYS[2]
local userId = tonumber(ARGV[1])
local isLiked = tonumber(ARGV[2])


local isMember = redis.call('SISMEMBER', key2, userId)
if isLiked == 1 then
    -- 如果当前状态为已点赞，则取消点赞
    if isMember == 1 then
        redis.call('SREM', key2, userId)
        redis.call('DECR', key1)
        return 1 -- 表示取消点赞成功
    else
        return 0 -- 表示不允许操作
    end
else
    -- 如果当前状态为未点赞，则点赞
    if isMember == 1 then
        return 0 -- 表示不允许操作
    else
        redis.call('SADD', key2, userId)
        redis.call('INCR', key1)
        return 2 -- 表示点赞成功
    end
end
