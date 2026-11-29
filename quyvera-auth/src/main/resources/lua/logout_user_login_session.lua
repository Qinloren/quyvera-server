
---@diagnostic disable: undefined-global

local currentAccessId = redis.call('HGET', KEYS[1], 'accessId')

if not currentAccessId then
    redis.call('SREM', KEYS[2], ARGV[1])
end

if currentAccessId ~= ARGV[2] then
    return -1
end

redis.call('DEL', KEYS[1])
redis.call('SREM', KEYS[2], ARGV[1])

return 1