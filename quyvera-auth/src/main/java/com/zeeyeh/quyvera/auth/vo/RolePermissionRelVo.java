package com.zeeyeh.quyvera.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/30 16:07
 */
@Data
@AllArgsConstructor
public class RolePermissionRelVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联Id
     */
    private Long id;

    /**
     * 角色Id
     */
    private Long roleId;

    /**
     * 权限Id
     */
    private Long permissionId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
