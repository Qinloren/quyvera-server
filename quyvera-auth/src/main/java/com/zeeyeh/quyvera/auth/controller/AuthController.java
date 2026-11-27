package com.zeeyeh.quyvera.auth.controller;

import com.zeeyeh.quyvera.auth.service.AuthService;
import com.zeeyeh.quyvera.auth.vo.LoginVo;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginEvent;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginParam;
import com.zeeyeh.quyvera.plugin.sdk.event.auth.AuthLoginPostEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.auth.AuthLoginPreEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/17 10:59
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthService authService, PasswordEncoder passwordEncoder) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 登录
     * @param type 登录类型
     * @param params 登录参数
     * @return 登录结果
     */
    @PostMapping("/login")
    @ResponseBody
    @PluginEvent(value = AuthLoginPreEvent.class, params = {
            @PluginParam(name = "type", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "params", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = AuthLoginPostEvent.class, phase = PluginEvent.Phase.POST)
    public LoginVo login(@RequestParam("type") String type, @RequestParam Map<String, Object> params, HttpServletRequest request) {
        return authService.login(type, params, request);
    }
}
