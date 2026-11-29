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

    @Bean
    public DefaultRedisScript<Long> logoutUserLoginSessionScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/logout_user_login_session.lua"));
        script.setResultType(Long.class);
        return script;
    }

    @Bean
    public DefaultRedisScript<Long> rotateRefreshTokenScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/refresh_access_token.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
