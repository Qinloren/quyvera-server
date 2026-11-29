---@diagnostic disable: undefined-global
-- KEYS[1] Session Redis Key
--
-- ARGV[1] oldAccessId
-- ARGV[2] oldRefreshId
-- ARGV[3] newAccessId

if redis.call('EXISTS', KEYS[1]) == 0 then
    return 0
end

local currentAccessId = redis.call('HGET', KEYS[1], 'accessId')
local currentRefreshId = redis.call('HGET', KEYS[1], 'refreshId')

if not currentAccessId or not currentRefreshId then
    return -1
end

if currentAccessId ~= ARGV[1] then
    return -2
end

if currentRefreshId ~= ARGV[2] then
    return -3
end

redis.call('HSET', KEYS[1], 'accessId', ARGV[3])

return 1