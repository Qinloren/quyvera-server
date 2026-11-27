package com.zeeyeh.quyvera.auth.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/22 21:11
 */
@Data
@AllArgsConstructor
public class UserLoginLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
     * 创建时间
     */
    private LocalDateTime createTime;
}
