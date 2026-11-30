package com.zeeyeh.quyvera.auth.controller;

import com.zeeyeh.quyvera.plugin.sdk.event.role.rel.RoleBindUserPostEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.role.rel.RoleBindUserPreEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.role.rel.RoleUnBindUserPostEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.role.rel.RoleUnBindUserPreEvent;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.RoleRef;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.UserRef;
import com.zeeyeh.quyvera.auth.dto.RoleCreateDto;
import com.zeeyeh.quyvera.auth.dto.RolePageQueryDto;
import com.zeeyeh.quyvera.auth.dto.RoleUpdateDto;
import com.zeeyeh.quyvera.auth.dto.UserRoleRelPageQueryDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.RoleService;
import com.zeeyeh.quyvera.auth.service.UserRoleRelService;
import com.zeeyeh.quyvera.auth.vo.RoleVo;
import com.zeeyeh.quyvera.auth.vo.UserRoleRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginEvent;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginParam;
import com.zeeyeh.quyvera.plugin.sdk.event.role.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/11/29 17:07
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final UserRoleRelService userRoleRelService;

    /**
     * 创建角色
     * @param dto 角色创建参数
     * @return 角色信息
     */
    @PostMapping("/create")
    @ResponseBody
    @PluginEvent(RoleCreatePreEvent.class)
    @PluginEvent(RoleCreatePostEvent.class)
    public RoleVo create(@RequestBody RoleCreateDto dto) {
        return roleService.createRole(dto);
    }

    /**
     * 更新角色信息
     * @param roleId 角色Id
     * @param dto 角色更新信息
     * @return 角色信息
     */
    @PostMapping("/update/{rid}")
    @ResponseBody
    @PluginEvent(value = RoleUpdatePreEvent.class, params = {
            @PluginParam(name = "rid", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "rid", mode = PluginParam.Mode.BEAN)
    })
    @PluginEvent(value = RoleUpdatePostEvent.class, phase = PluginEvent.Phase.POST)
    public RoleVo update(@PathVariable("rid") Long roleId, @RequestBody RoleUpdateDto dto) {
        return roleService.updateRole(roleId, dto);
    }

    /**
     * 查询角色详情
     * @param type 类型
     * @param key 查询key
     * @return 角色详情
     */
    @GetMapping({
            "/detail/{key}",
            "/detail/{type}/{key}"
    })
    @ResponseBody
    @PluginEvent(value = RoleFindDetailPreEvent.class, params = {
            @PluginParam(name = "type", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "key", mode =  PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleFindDetailPostEvent.class, phase = PluginEvent.Phase.POST)
    public RoleVo detail(@PathVariable("type") String type, @PathVariable("key") String key) {
        if (StringUtils.isBlank(type) && StringUtils.isNumeric(key)) {
            return roleService.getRoleById(Long.parseLong(key));
        }
        return switch (type) {
            case "code" -> roleService.getRoleByCode(key);
            case "name" -> roleService.getRoleByName(key);
            default -> throw new BusinessExceptions(AuthErrorCode.ROLE_DETAIL_INVALID_TYPE);
        };
    }

    /**
     * 搜索角色
     * @param dto 查询条件
     * @return 角色信息
     */
    @GetMapping("/search")
    @ResponseBody
    @PluginEvent(RoleSearchPreEvent.class)
    @PluginEvent(value = RoleSearchPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<RoleVo> search(RolePageQueryDto dto) {
        return roleService.pageQuery(dto);
    }

    /**
     * 更新角色状态
     * @param roleId 角色Id
     * @param status 角色状态
     */
    @PostMapping("/update/status/{rid}")
    @PluginEvent(value = RoleUpdateStatusPreEvent.class, params = {
            @PluginParam(name = "roleId", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "status", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleUpdateStatusPostEvent.class, phase = PluginEvent.Phase.POST)
    public void updateStatus(@PathVariable("rid") Long roleId, @RequestParam("status") Boolean status) {
        roleService.updateStatus(roleId, status);
    }

    /**
     * 绑定用户角色
     * @param user 用户
     * @param role 角色
     * @return 用户-角色关联视图对象
     */
    @PostMapping("/bind/{user}/{role}")
    @PluginEvent(value = RoleBindUserPreEvent.class, params = {
            @PluginParam(name = "user", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "role", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleBindUserPostEvent.class, phase = PluginEvent.Phase.POST)
    public UserRoleRelVo bindUser(@PathVariable UserRef user, @PathVariable RoleRef role) {
        return userRoleRelService.bind(user, role);
    }

    /**
     * 解绑用户角色
     * @param user 用户
     * @param role 角色
     * @return 用户-角色关联视图对象
     */
    @PostMapping("/unbind/{user}/{role}")
    @PluginEvent(value = RoleUnBindUserPreEvent.class, params = {
            @PluginParam(name = "user", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "role", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = RoleUnBindUserPostEvent.class, phase = PluginEvent.Phase.POST)
    public UserRoleRelVo unbindUser(@PathVariable UserRef user, @PathVariable RoleRef role) {
        return userRoleRelService.unbind(user, role);
    }

    /**
     * 获取用户角色信息
     * @param userId 用户Id
     * @return 用户-角色关联视图对象
     */
    @GetMapping("/user/{uid}")
    @PluginEvent(RoleFindDetailPreEvent.class)
    @PluginEvent(value = RoleFindDetailPostEvent.class, phase = PluginEvent.Phase.POST)
    public UserRoleRelVo detailByUser(@PathVariable("uid") Long userId) {
        return userRoleRelService.getRelByUserId(userId);
    }

    /**
     * 分页查询用户关联角色
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    @GetMapping("/search/user")
    @PluginEvent(RoleSearchPreEvent.class)
    @PluginEvent(value = RoleSearchPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<UserRoleRelVo> searchByUser(UserRoleRelPageQueryDto dto) {
        return userRoleRelService.pageQuery(dto);
    }
}
