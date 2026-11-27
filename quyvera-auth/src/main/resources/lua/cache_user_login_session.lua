
---@diagnostic disable: undefined-global

--[[
    保存用户登录 Session

    KEYS[1]：Session Hash Key
    KEYS[2]：用户 Session Set Key

    ARGV[1]：Session ID
    ARGV[2]：Session 过期时间（秒）
    ARGV[3...]：Hash 字段和值，成对传入

    返回值：
    1：保存成功
    Redis error：保存失败
]]

local sessionKey = KEYS[1]
local sessionsKey = KEYS[2]

local sessionId = ARGV[1]
local expireSeconds = tonumber(ARGV[2])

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

if not expireSeconds
    or expireSeconds <= 0
    or expireSeconds ~= math.floor(expireSeconds) then

    return redis.error_reply("Invalid expiration")
end

if #ARGV < 4 or (#ARGV - 2) % 2 ~= 0 then
    return redis.error_reply("Invalid hash arguments")
end

-- =====================================
-- 2. Hash 字段校验
-- =====================================

for i = 3, #ARGV, 2 do

    local field = ARGV[i]
    local value = ARGV[i + 1]

    if not field or field == "" then
        return redis.error_reply("Invalid hash field")
    end

    if not value then
        return redis.error_reply("Invalid hash value")
    end

end

-- =====================================
-- 3. Redis Key 类型校验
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
-- 4. 写入 Session Hash
-- =====================================

for i = 3, #ARGV, 2 do

    redis.call(
        "HSET",
        sessionKey,
        ARGV[i],
        ARGV[i + 1]
    )

end

-- =====================================
-- 5. 设置 Session Hash 过期时间
-- =====================================

local expireResult = redis.call(
    "EXPIRE",
    sessionKey,
    expireSeconds
)

-- EXPIRE 返回 0 表示 Key 不存在
if expireResult ~= 1 then

    redis.call("DEL", sessionKey)

    return redis.error_reply("Failed to set session expiration")

end

-- =====================================
-- 6. 添加 Session ID 到用户集合
-- =====================================

redis.call(
    "SADD",
    sessionsKey,
    sessionId
)

return 1
