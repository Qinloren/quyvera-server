package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogPageQueryDto;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

/**
 * 登录历史业务接口
 * @author Administrator
 * @date  2026-10-23 23:40:26
 */
public interface UserLoginLogService extends IService<UserLoginLog> {

    /**
     * 保存登录记录
     *
     * @param dto 登录信息
     */
    void createLoginLog(UserLoginLogCreateDto dto);

    /**
     * 登录记录分页查询
     * @param dto 登录记录分页查询参数
     * @return 登录记录分页信息
     */
    PageResult<UserLoginLogVo> pageQuery(UserLoginLogPageQueryDto dto);
}
