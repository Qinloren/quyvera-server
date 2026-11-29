package com.zeeyeh.quyvera.auth.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 登录记录分页查询参数
 * @author Qinloren
 * @date 2026/11/29 15:21
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class UserLoginLogPageQueryDto {

    /**
     * 历史Id
     */
    private Long id;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 登录方式
     */
    private String loginType;

    /**
     * 登录IP
     */
    private String ip;

    /**
     * IP归属地
     */
    private String location;

    /**
     * 登录设备信息
     */
    private String device;

    /**
     * 结果状态：0=失败、1=成功
     */
    private Boolean status;

    /**
     * 失败原因
     */
    private String failReason;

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
