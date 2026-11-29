package com.zeeyeh.quyvera.plugin.sdk.event.user;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户记录分页查询前事件
 * @author Qinloren
 * @date 2026/11/29 15:38
 */
public class UserLoginLogSearchPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 历史Id
     */
    @Getter
    @Setter
    private Long id;

    /**
     * 用户Id
     */
    @Getter
    @Setter
    private Long userId;

    /**
     * 登录方式
     */
    @Getter
    @Setter
    private String loginType;

    /**
     * 登录IP
     */
    @Getter
    @Setter
    private String ip;

    /**
     * IP归属地
     */
    @Getter
    @Setter
    private String location;

    /**
     * 登录设备信息
     */
    @Getter
    @Setter
    private String device;

    /**
     * 结果状态：0=失败、1=成功
     */
    @Getter
    @Setter
    private Boolean status;

    /**
     * 失败原因
     */
    @Getter
    @Setter
    private String failReason;

    /**
     * 创建起始时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeEnd;

    /**
     * 排序字段
     */
    @Getter
    @Setter
    private String sort;

    /**
     * 当前页码
     */
    @Getter
    @Setter
    private Integer page;

    /**
     * 每页大小
     */
    @Getter
    @Setter
    private Integer size;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
