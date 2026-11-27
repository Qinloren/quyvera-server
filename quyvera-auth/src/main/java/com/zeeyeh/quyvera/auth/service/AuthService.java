package com.zeeyeh.quyvera.auth.service;

import com.zeeyeh.quyvera.auth.vo.LoginVo;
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
}
