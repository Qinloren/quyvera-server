package com.zeeyeh.quyvera.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录历史表 Mapper 接口
 * @author Qinloren
 * @date  2026-10-23 23:40:26
 */
@Mapper
public interface UserLoginLogMapper extends BaseMapper<UserLoginLog> {

}




