package com.zeeyeh.quyvera.plugin.sdk.event.user;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.user.entity.UserBanVo;
import com.zeeyeh.quyvera.plugin.sdk.event.user.enums.UserBanStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 搜索用户封禁列表后事件
 * @author Qinloren
 * @date 2026/11/16 18:05
 */
public class UserSearchBanPostEvent extends Event {

    /**
     * 结果列表
     */
    private List<UserBanVo> results;

    /**
     * 当前页码
     */
    private long number;

    /**
     * 每页记录数
     */
    private long size;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 总页数
     */
    private long pages;

    /**
     * 是否是第一页
     */
    private boolean first;

    /**
     * 是否是最后一页
     */
    private boolean last;

    /**
     * 是否拥有上一页
     */
    private boolean previous;

    /**
     * 是否拥有下一页
     */
    private boolean next;
}
