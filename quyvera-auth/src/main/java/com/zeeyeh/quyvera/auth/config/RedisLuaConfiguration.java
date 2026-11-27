package com.zeeyeh.quyvera.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * redis原子化脚本配置
 * @author Qinloren
 * @date 2026/11/27 21:36
 */
@Configuration
public class RedisLuaConfiguration {

    @Bean
    public DefaultRedisScript<Long> cacheUserLoginSessionScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/cache_user_login_session.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
