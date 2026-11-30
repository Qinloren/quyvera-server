package com.zeeyeh.quyvera.auth.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/29 19:07
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class UserRoleRelPageQueryDto {

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 角色Id
     */
    private Long roleId;

    /**
     * 创建起始时间
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    private LocalDateTime createTimeEnd;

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
