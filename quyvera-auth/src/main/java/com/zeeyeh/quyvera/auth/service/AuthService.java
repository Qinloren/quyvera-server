package com.zeeyeh.quyvera.auth.service;

import com.zeeyeh.quyvera.auth.dto.RegisterDto;
import com.zeeyeh.quyvera.auth.vo.LoginVo;
import com.zeeyeh.quyvera.auth.vo.RefreshVo;
import com.zeeyeh.quyvera.plugin.sdk.event.user.entity.UserVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/10/24 15:40
 */
public interface AuthService {

    /**
     * 登录
     * @param type 登录方式
     * @param params 登录参数
     * @param request 请求
     * @return 登录结果
     */
    LoginVo login(String type, Map<String, Object> params, HttpServletRequest request);

    /**
     * 注册
     * @param dto 注册参数
     * @param request 请求
     * @return 用户信息
     */
    UserVo register(RegisterDto dto, HttpServletRequest request);

    /**
     * 退出登录
     * @param userId 用户Id
     * @param sessionId sessionId
     * @param accessId accessId
     */
    void logout(Long userId, String sessionId, String accessId);

    /**
     * 刷新 Token
     * @param refreshToken 刷新Token
     * @return 刷新结果
     */
    RefreshVo refresh(String refreshToken);
}
