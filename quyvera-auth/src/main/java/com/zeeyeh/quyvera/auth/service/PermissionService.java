package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.auth.domain.Permission;
import com.zeeyeh.quyvera.auth.dto.PermissionCreateDto;
import com.zeeyeh.quyvera.auth.dto.PermissionPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.PermissionUpdateDto;
import com.zeeyeh.quyvera.auth.vo.PermissionVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 权限业务接口
 * @author Administrator
 * @date 2026-11-30 12:08:59
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 创建权限
     * @param dto 权限创建参数
     * @return 权限详情
     */
    PermissionVo createPermission(PermissionCreateDto dto);

    /**
     * 更新权限信息
     * @param permissionId 权限Id
     * @param dto 权限更新请求参数
     * @return 权限详情
     */
    PermissionVo updatePermission(Long permissionId, PermissionUpdateDto dto);

    /**
     * 删除权限
     * @param permissionId 权限Id
     */
    void deletePermission(Long permissionId);

    /**
     * 获取权限详情
     * @param permissionId 权限Id
     * @return 权限详情
     */
    PermissionVo getPermissionById(Long permissionId);

    /**
     * 获取权限详情
     * @param code 权限编码
     * @return 权限详情
     */
    PermissionVo getPermissionByCode(String code);

    /**
     * 分页查询权限
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<PermissionVo> pageQuery(PermissionPageQueryDto dto);

    /**
     * 分页查询权限
     * @param dto 分页查询参数
     * @return 树型权限结构
     */
    List<PermissionVo> pageQueryTree(PermissionPageQueryDto dto);

    /**
     * 批量根据角色Id获取所有权限编码列表
     * @param roleIds 角色Id列表
     * @return 权限编码列表
     */
    Set<String> listPermissionCodesByRoleIds(Collection<Long> roleIds);
}
