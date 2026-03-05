-- rate_limiter.lua
-- 功能：原子性地实现计数器限流
-- KEYS[1]: 限流的key
-- ARGV[1]: 时间窗口内最大访问次数
-- ARGV[2]: 时间窗口大小(秒)

local key = KEYS[1]
local max = tonumber(ARGV[1])
local ttl = tonumber(ARGV[2])

local current = redis.call('GET', key)
if current == false then
    -- key 不存在，创建并设置过期时间
    redis.call('SET', key, 1, 'EX', ttl)
    return 1 -- 表示允许访问
else
    current = tonumber(current)
    if current < max then
        -- 未超过阈值，计数加1
        redis.call('INCR', key)
        return 1
    else
        -- 超过阈值，拒绝访问
        return 0
    end
end