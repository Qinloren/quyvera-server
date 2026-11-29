package com.zeeyeh.quyvera.auth.vo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/29 18:30
 */
public class UserRoleRelVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联Id
     */
    private Long id;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 角色Id
     */
    private Long roleId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
