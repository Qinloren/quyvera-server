package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Qinloren
 * @date 2026/11/22 21:27
 */
@Data
@AllArgsConstructor
@AutoMapper(target = UserLoginLog.class)
public class UserLoginLogCreateDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
}
