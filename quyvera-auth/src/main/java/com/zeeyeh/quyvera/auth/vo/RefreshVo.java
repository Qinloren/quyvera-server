package com.zeeyeh.quyvera.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 刷新Token响应
 * @author Qinloren
 * @date 2026/11/29 12:35
 */
@Data
@AllArgsConstructor
public class RefreshVo {
    /**
     * 新访问令牌
     */
    private String accessToken;
}
