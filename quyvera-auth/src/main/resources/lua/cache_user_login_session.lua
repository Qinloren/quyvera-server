
---@diagnostic disable: undefined-global

--[[
    退出当前用户登录 Session

    KEYS[1]：Session Hash Key
    KEYS[2]：用户 Session Set Key

    ARGV[1]：Session ID（JSON 序列化）
    ARGV[2]：当前请求的 Access ID（JSON 序列化）

    返回值：
     1：注销成功
     0：Session 不存在
    -1：Access ID 不匹配
]]

local sessionKey = KEYS[1]
local sessionsKey = KEYS[2]

local sessionId = ARGV[1]
local accessId = ARGV[2]

-- =====================================
-- 1. 参数校验
-- =====================================

if not sessionKey or sessionKey == "" then
    return redis.error_reply("Invalid session key")
end

if not sessionsKey or sessionsKey == "" then
    return redis.error_reply("Invalid sessions key")
end

if not sessionId or sessionId == "" then
    return redis.error_reply("Invalid session ID")
end

if not accessId or accessId == "" then
    return redis.error_reply("Invalid access ID")
end

-- =====================================
-- 2. Redis Key 类型校验
-- =====================================

local sessionType = redis.call("TYPE", sessionKey).ok
local sessionsType = redis.call("TYPE", sessionsKey).ok

if sessionType ~= "none" and sessionType ~= "hash" then
    return redis.error_reply("Session key type is invalid")
end

if sessionsType ~= "none" and sessionsType ~= "set" then
    return redis.error_reply("Sessions key type is invalid")
end

-- =====================================
-- 3. 获取当前 Session 的 Access ID
-- =====================================

local currentAccessId = redis.call(
    "HGET",
    sessionKey,
    "accessId"
)

-- =====================================
-- 4. Session 不存在
-- =====================================

if not currentAccessId then

    -- 清理可能残留的 Session ID
    redis.call(
        "SREM",
        sessionsKey,
        sessionId
    )

    return 0

end

-- =====================================
-- 5. 校验 Access ID
-- =====================================

if currentAccessId ~= accessId then
    return -1
end

-- =====================================
-- 6. 删除当前 Session
-- =====================================

redis.call("DEL", sessionKey)

-- 从用户 Session 集合中移除
redis.call(
    "SREM",
    sessionsKey,
    sessionId
)

return 1
