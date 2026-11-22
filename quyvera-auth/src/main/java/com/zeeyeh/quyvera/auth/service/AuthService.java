package com.zeeyeh.quyvera.auth.service;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/10/24 15:40
 */
public interface AuthService {
    Map<String, Object> login(String type, Map<String, Object> params);
}
