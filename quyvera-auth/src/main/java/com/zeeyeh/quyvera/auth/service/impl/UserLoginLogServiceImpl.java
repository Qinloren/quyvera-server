package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.UserLoginLogConvert;
import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.mapper.UserLoginLogMapper;
import com.zeeyeh.quyvera.auth.service.UserLoginLogService;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 登录历史业务接口实现
 * @author Qinloren
 * @date  2026-10-23 23:40:26
 */
@Service
public class UserLoginLogServiceImpl extends ServiceImpl<UserLoginLogMapper, UserLoginLog>
    implements UserLoginLogService{

    private final UserLoginLogConvert userLoginLogConvert;
    private final Snowflake snowflake;

    public UserLoginLogServiceImpl(UserLoginLogConvert userLoginLogConvert, Snowflake snowflake) {
        this.userLoginLogConvert = userLoginLogConvert;
        this.snowflake = snowflake;
    }

    @Override
    public UserLoginLogVo createLoginLog(UserLoginLogCreateDto dto) {
        BusinessAsserts.check(!StringUtils.isBlank(dto.getLoginType()), AuthErrorCode.AUTH_LOGIN_TYPE_NOT_NULL);
        UserLoginLog userLoginLog = userLoginLogConvert.toEntity(dto);
        userLoginLog.setId(snowflake.nextId());
        userLoginLog.setCreateTime(LocalDateTime.now());
        this.save(userLoginLog);
        return userLoginLogConvert.toVo(userLoginLog);
    }
}




