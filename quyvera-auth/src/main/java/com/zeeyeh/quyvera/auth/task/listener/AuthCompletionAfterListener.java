package com.zeeyeh.quyvera.auth.task.listener;

import cn.hutool.extra.servlet.JakartaServletUtil;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.service.UserLoginLogService;
import com.zeeyeh.quyvera.auth.task.event.AuthCompletionEvent;
import com.zeeyeh.quyvera.plugin.sdk.auth.AuthData;
import com.zeeyeh.quyvera.plugin.sdk.auth.AuthResult;
import com.zeeyeh.quyvera.plugin.sdk.auth.UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.service.Ip2Region;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * @author Qinloren
 * @date 2026/11/22 22:01
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthCompletionAfterListener {
    private final UserLoginLogService userLoginLogService;
    private final Ip2Region ip2Region;

    @Async("loginLogExecutor")
    @EventListener
    public void handleAuthCompletionAfter(AuthCompletionEvent authCompletionEvent) {
        try {
            AuthResult authResult = authCompletionEvent.getAuthResult();
            HttpServletRequest request = authCompletionEvent.getRequest();
            AuthData data = authResult.getData();
            UserInfo userInfo = data.getUserInfo();
            Long userId = Long.valueOf(String.valueOf(userInfo.getId()));
            String ip = JakartaServletUtil.getClientIP(request);
            String deviceName = JakartaServletUtil.getHeader(request, "X-Device-Name", StandardCharsets.UTF_8);
            String location = ip2Region.search(ip);
            userLoginLogService.createLoginLog(new UserLoginLogCreateDto(
                    userId,
                    authCompletionEvent.getLoginType(),
                    ip,
                    location,
                    deviceName,
                    authResult.isSuccess(),
                    authResult.getErrorMessage()
            ));
        } catch (Exception e) {
            log.error("异步保存用户登录记录失败: {}", authCompletionEvent.getAuthResult());
        }
    }
}
