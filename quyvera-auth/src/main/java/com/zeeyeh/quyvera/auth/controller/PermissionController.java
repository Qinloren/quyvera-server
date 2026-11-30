package com.zeeyeh.quyvera.auth.controller;

import com.zeeyeh.quyvera.plugin.sdk.model.domain.PermissionRef;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.RoleRef;
import com.zeeyeh.quyvera.auth.dto.PermissionCreateDto;
import com.zeeyeh.quyvera.auth.dto.PermissionPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.PermissionUpdateDto;
import com.zeeyeh.quyvera.auth.dto.RolePermissionRelPageQueryDto;
import com.zeeyeh.quyvera.auth.service.PermissionService;
import com.zeeyeh.quyvera.auth.service.RolePermissionRelService;
import com.zeeyeh.quyvera.auth.vo.PermissionVo;
import com.zeeyeh.quyvera.auth.vo.RolePermissionRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginEvent;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginParam;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.*;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.rel.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/11/30 15:06
 */
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final RolePermissionRelService rolePermissionRelService;

    /**
     * 创建权限
     * @param dto 权限参数
     * @return 权限详情
     */
    @PostMapping("/create")
    @ResponseBody
    @PluginEvent(PermissionCreatePreEvent.class)
    @PluginEvent(value = PermissionCreatePostEvent.class, phase = PluginEvent.Phase.POST)
    public PermissionVo create(@RequestBody PermissionCreateDto dto) {
        return permissionService.createPermission(dto);
    }

    /**
     * 更新权限
     * @param permissionId 权限Id
     * @param dto 更新参数
     * @return 权限详情
     */
    @PostMapping("/update/{permissionId}")
    @ResponseBody
    @PluginEvent(value = PermissionUpdatePreEvent.class, params = {
            @PluginParam(name = "permissionId", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "dto", mode = PluginParam.Mode.BEAN)
    })
    @PluginEvent(value = PermissionUpdatePostEvent.class, phase = PluginEvent.Phase.POST)
    public PermissionVo update(@PathVariable("permissionId") Long permissionId, @RequestBody PermissionUpdateDto dto) {
        return permissionService.updatePermission(permissionId, dto);
    }

    /**
     * 删除权限
     * @param permissionId 权限Id
     */
    @PostMapping("/delete")
    @PluginEvent(PermissionDeletePreEvent.class)
    @PluginEvent(value = PermissionDeletePostEvent.class, phase = PluginEvent.Phase.POST)
    public void delete(@RequestParam("permissionId") Long permissionId) {
        permissionService.deletePermission(permissionId);
    }

    /**
     * 查询权限详情
     * @param key 查询键
     * @return 权限详情
     */
    @GetMapping("/detail/{key}")
    @ResponseBody
    @PluginEvent(PermissionFindDetailPreEvent.class)
    @PluginEvent(value = PermissionFindDetailPostEvent.class, phase = PluginEvent.Phase.POST)
    public PermissionVo detail(@PathVariable("key") String key) {
        if (StringUtils.isNumeric(key)) {
            return permissionService.getPermissionById(Long.parseLong(key));
        }
        return permissionService.getPermissionByCode(key);
    }

    /**
     * 权限搜索
     * @param dto 分页查询参数
     * @return 分页结果
     */
    @GetMapping("/search")
    @ResponseBody
    @PluginEvent(PermissionSearchPreEvent.class)
    @PluginEvent(value = PermissionSearchPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<PermissionVo> pageQuery(PermissionPageQueryDto dto) {
        return permissionService.pageQuery(dto);
    }

    /**
     * 权限树搜索
     * @param dto 分页查询参数
     * @return 分页结果
     */
    @GetMapping("/search/tree")
    @ResponseBody
    @PluginEvent(PermissionSearchTreePreEvent.class)
    @PluginEvent(value = PermissionSearchTreePostEvent.class, phase = PluginEvent.Phase.POST)
    public List<PermissionVo> pageQueryTree(PermissionPageQueryDto dto) {
        return permissionService.pageQueryTree(dto);
    }


    /**
     * 绑定角色权限
     * @param role 角色
     * @param permission 权限
     * @return 角色-权限关联信息
     */
    @PostMapping("/bind/{role}/{permission}")
    @ResponseBody
    @PluginEvent(value = RoleBindPermissionPreEvent.class, params = {
            @PluginParam(name = "role", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "permission", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleBindPermissionPostEvent.class, phase = PluginEvent.Phase.POST)
    public RolePermissionRelVo bindRole(@PathVariable RoleRef role, @PathVariable PermissionRef permission) {
        return rolePermissionRelService.bind(role, permission);
    }

    /**
     * 解绑角色权限
     * @param role 角色
     * @param permission 权限
     * @return 角色-权限关联信息
     */
    @PostMapping("/unbind/{role}/{permission}")
    @ResponseBody
    @PluginEvent(value = RoleUnBindPermissionPreEvent.class, params = {
            @PluginParam(name = "role", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "permission", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleUnBindPermissionPostEvent.class, phase = PluginEvent.Phase.POST)
    public RolePermissionRelVo unbindRole(@PathVariable RoleRef role, @PathVariable PermissionRef permission) {
        return rolePermissionRelService.unbind(role, permission);
    }

    /**
     * 获取角色关联所有权限
     * @param roleId 角色Id
     * @return 权限列表
     */
    @GetMapping("/list/role")
    @ResponseBody
    @PluginEvent(RoleListPermissionPreEvent.class)
    @PluginEvent(value = RoleListPermissionPostEvent.class, phase = PluginEvent.Phase.POST)
    public List<RolePermissionRelVo> listByRole(Long roleId) {
        return rolePermissionRelService.listRelByRoleId(roleId);
    }

    /**
     * 分页查询角色关联权限
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    @GetMapping("/search/role")
    @ResponseBody
    @PluginEvent(RoleSearchPermissionPreEvent.class)
    @PluginEvent(value = RoleSearchPermissionPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<RolePermissionRelVo> searchByRole(RolePermissionRelPageQueryDto dto) {
        return rolePermissionRelService.pageQuery(dto);
    }
}
