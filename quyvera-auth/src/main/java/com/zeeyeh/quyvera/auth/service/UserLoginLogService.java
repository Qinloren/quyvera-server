package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;

/**
 * 登录历史业务接口
* @author Administrator
* @date  2026-10-23 23:40:26
*/
public interface UserLoginLogService extends IService<UserLoginLog> {

    /**
     * 保存登录记录
     * @param dto 登录信息
     * @return 保存结果
     */
    UserLoginLogVo createLoginLog(UserLoginLogCreateDto dto);
}
