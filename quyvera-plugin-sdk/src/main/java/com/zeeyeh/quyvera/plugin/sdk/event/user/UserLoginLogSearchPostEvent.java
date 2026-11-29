package com.zeeyeh.quyvera.plugin.sdk.event.user;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户记录分页查询后事件
 * @author Qinloren
 * @date 2026/11/29 15:42
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserLoginLogSearchPostEvent extends Event {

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
    private String sort;

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;
}
