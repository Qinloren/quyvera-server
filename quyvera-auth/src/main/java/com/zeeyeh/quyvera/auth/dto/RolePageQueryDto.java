package com.zeeyeh.quyvera.auth.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/29 16:19
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class RolePageQueryDto {

    /**
     * 角色Id
     */
    private Long id;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 状态：0=启用、1=禁用
     */
    private Boolean status;

    /**
     * 创建起始时间
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    private LocalDateTime createTimeEnd;

    /**
     * 更新起始时间
     */
    private LocalDateTime updateTimeStart;

    /**
     * 更新截止时间
     */
    private LocalDateTime updateTimeEnd;

    /**
     * 排序字段
     */
    @Builder.Default
    private String sort = "createTime";

    /**
     * 当前页码
     */
    @Builder.Default
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Builder.Default
    private Integer size = 10;
}
