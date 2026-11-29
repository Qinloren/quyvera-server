package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.auth.domain.Role;
import com.zeeyeh.quyvera.auth.dto.RoleCreateDto;
import com.zeeyeh.quyvera.auth.dto.RolePageQueryDto;
import com.zeeyeh.quyvera.auth.dto.RoleUpdateDto;
import com.zeeyeh.quyvera.auth.vo.RoleVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

import java.util.Collection;
import java.util.List;

/**
 * 角色业务接口
 * @author Qinloren
 * @date 2026-11-29 15:52:08
 */
public interface RoleService extends IService<Role> {

    /**
     * 创建角色
     * @param dto 角色创建请求参数
     * @return 角色信息
     */
    RoleVo createRole(RoleCreateDto dto);

    /**
     * 更新角色信息
     * @param dto 角色更新请求参数
     * @return 角色信息
     */
    RoleVo updateRole(Long roleId, RoleUpdateDto dto);

    /**
     * 获取角色信息
     * @param roleId 角色Id
     * @return 角色信息
     */
    RoleVo getRoleById(Long roleId);

    /**
     * 获取角色信息
     * @param code 角色编码
     * @return 角色信息
     */
    RoleVo getRoleByCode(String code);

    /**
     * 获取角色信息
     * @param name 角色名称
     * @return 角色信息
     */
    RoleVo getRoleByName(String name);

    /**
     * 分页查询角色信息
     * @param dto 分页查询请求参数
     * @return 分页查询结果
     */
    PageResult<RoleVo> pageQuery(RolePageQueryDto dto);

    /**
     * 更新角色状态
     * @param roleId 角色Id
     * @param status 角色状态
     */
    void updateStatus(Long roleId, Boolean status);

    /**
     * 检查角色编码是否可用
     * @param code 角色编码
     * @return 是否可用
     */
    boolean isRoleCodeAvailable(String code);
}
