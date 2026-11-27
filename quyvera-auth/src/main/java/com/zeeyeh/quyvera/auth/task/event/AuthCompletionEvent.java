package com.zeeyeh.quyvera.auth.task.event;

import com.zeeyeh.quyvera.plugin.sdk.auth.AuthResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

/**
 * 认证完成事件
 * @author Qinloren
 * @date 2026/11/22 21:41
 */
@Data
@AllArgsConstructor
public class AuthCompletionEvent {

    /**
     * 登录方式
     */
    private String loginType;

    /**
     * 认证结果数据
     */
    AuthResult authResult;

    /**
     * 请求
     */
    HttpServletRequest request;
}
