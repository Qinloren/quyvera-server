package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.RoleRef;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.UserRef;
import com.zeeyeh.quyvera.auth.domain.UserRoleRel;
import com.zeeyeh.quyvera.auth.dto.UserRoleRelPageQueryDto;
import com.zeeyeh.quyvera.auth.vo.UserRoleRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

/**
 * 用户-角色关联业务接口
* @author Qinloren
* @date 2026-11-29 15:52:08
*/
public interface UserRoleRelService extends IService<UserRoleRel> {

    /**
     * 绑定用户角色
     * @param user 用户
     * @param role 角色
     * @return 用户-角色关联视图对象
     */
    UserRoleRelVo bind(UserRef user, RoleRef role);

    /**
     * 解绑用户角色
     * @param user 用户
     * @param role 角色
     * @return 用户-角色关联视图对象
     */
    UserRoleRelVo unbind(UserRef user, RoleRef role);

    /**
     * 获取用户-角色关联
     * @param userId 用户Id
     * @return 用户-角色关联
     */
    UserRoleRelVo getRelByUserId(Long userId);

    /**
     * 分页查询
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<UserRoleRelVo> pageQuery(UserRoleRelPageQueryDto dto);
}
