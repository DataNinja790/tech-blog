-- check_and_incr_audit.lua
-- KEYS[1]: blog:audit:aliyun:count
-- ARGV[1]: 上限值 (例如 1000)
-- ARGV[2]: 过期时间 (例如 86400)

local current = redis.call('get', KEYS[1])
-- 如果没有值，将其视为 0
if not current then
    current = 0
else
    current = tonumber(current)
end

local limit = tonumber(ARGV[1])

if current >= limit then
    return 1 -- 已达上限，拒绝
else
    redis.call('incr', KEYS[1])
    -- 只有当计数器为 0 时（即第一次创建时）才设置过期，防止频繁覆盖过期时间
    if current == 0 then
        redis.call('expire', KEYS[1], ARGV[2])
    end
    return 0 -- 未达上限，通过
end