package com.zeeyeh.quyvera.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 当前用户信息
 * @author Qinloren
 * @date 2026/11/28 17:55
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserPrincipal implements Serializable {

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * sessionId
     */
    private String sessionId;

    /**
     * accessId
     */
    private String accessId;
}
