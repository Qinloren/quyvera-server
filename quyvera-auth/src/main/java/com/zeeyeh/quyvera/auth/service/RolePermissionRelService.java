package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.PermissionRef;
import com.zeeyeh.quyvera.auth.domain.RolePermissionRel;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.RoleRef;
import com.zeeyeh.quyvera.auth.dto.RolePermissionRelPageQueryDto;
import com.zeeyeh.quyvera.auth.vo.RolePermissionRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

import java.util.List;

/**
 * 角色-权限关联业务接口
 * @author Qinloren
 * @date 2026-11-30 12:08:59
 */
public interface RolePermissionRelService extends IService<RolePermissionRel> {

    /**
     * 绑定角色权限
     * @param role 角色
     * @param permission 权限
     * @return 角色-权限关联
     */
    RolePermissionRelVo bind(RoleRef role, PermissionRef permission);

    /**
     * 解绑角色权限
     * @param role 角色
     * @param permission 权限
     * @return 角色-权限关联
     */
    RolePermissionRelVo unbind(RoleRef role, PermissionRef permission);

    /**
     * 获取角色-权限关联列表
     * @param roleId 角色Id
     * @return 角色-权限关联立碑
     */
    List<RolePermissionRelVo> listRelByRoleId(Long roleId);

    /**
     * 分页查询角色-权限关联
     * @param dto 分页查询参数
     * @return 分页结果
     */
    PageResult<RolePermissionRelVo> pageQuery(RolePermissionRelPageQueryDto dto);
}
