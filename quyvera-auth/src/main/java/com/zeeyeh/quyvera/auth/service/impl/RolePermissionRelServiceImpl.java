package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.RolePermissionRelConvert;
import com.zeeyeh.quyvera.auth.domain.Permission;
import com.zeeyeh.quyvera.auth.domain.PermissionRef;
import com.zeeyeh.quyvera.auth.domain.RolePermissionRel;
import com.zeeyeh.quyvera.auth.domain.RoleRef;
import com.zeeyeh.quyvera.auth.dto.RolePermissionRelPageQueryDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.PermissionService;
import com.zeeyeh.quyvera.auth.service.RolePermissionRelService;
import com.zeeyeh.quyvera.auth.mapper.RolePermissionRelMapper;
import com.zeeyeh.quyvera.auth.service.RoleService;
import com.zeeyeh.quyvera.auth.vo.RolePermissionRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import org.jspecify.annotations.NonNull;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 角色-权限关联业务接口实现
* @author Qinloren
* @date 2026-11-30 12:08:59
*/
@Service
public class RolePermissionRelServiceImpl extends ServiceImpl<RolePermissionRelMapper, RolePermissionRel> implements RolePermissionRelService {

    private final RoleService roleService;
    private final PermissionService permissionService;
    private final Snowflake snowflake;
    private final RolePermissionRelConvert rolePermissionRelConvert;

    public RolePermissionRelServiceImpl(RoleService roleService, PermissionService permissionService, Snowflake snowflake, RolePermissionRelConvert rolePermissionRelConvert) {
        this.roleService = roleService;
        this.permissionService = permissionService;
        this.snowflake = snowflake;
        this.rolePermissionRelConvert = rolePermissionRelConvert;
    }

    @Override
    public RolePermissionRelVo bind(RoleRef role, PermissionRef permission) {
        Long roleId = requireRoleId(role);
        Long permissionId = requirePermissionId(permission);
        RolePermissionRel rolePermissionRel = new RolePermissionRel();
        rolePermissionRel.setId(snowflake.nextId());
        rolePermissionRel.setRoleId(roleId);
        rolePermissionRel.setPermissionId(permissionId);
        rolePermissionRel.setCreateTime(LocalDateTime.now());
        try {
            this.save(rolePermissionRel);
        } catch (DuplicateKeyException e) {
            throw new BusinessExceptions(AuthErrorCode.ROLE_ALREADY_BIND_PERMISSION);
        }
        return rolePermissionRelConvert.toVo(rolePermissionRel);
    }

    @Override
    public RolePermissionRelVo unbind(RoleRef role, PermissionRef permission) {
        Long roleId = requireRoleId(role);
        Long permissionId = requirePermissionId(permission);
        Optional<RolePermissionRel> relOptional = this.lambdaQuery()
                .eq(RolePermissionRel::getRoleId, roleId)
                .eq(RolePermissionRel::getPermissionId, permissionId)
                .oneOpt();
        BusinessAsserts.check(relOptional.isEmpty(), AuthErrorCode.ROLE_NOT_BIND_PERMISSION);
        RolePermissionRel rolePermissionRel = relOptional.get();
        boolean removed = this.removeById(rolePermissionRel.getId());
        BusinessAsserts.check(!removed, AuthErrorCode.ROLE_UNBIND_PERMISSION_FAILED);
        return rolePermissionRelConvert.toVo(rolePermissionRel);
    }

    private Long requireRoleId(@NonNull RoleRef ref) {
        return switch (ref) {
            case RoleRef.ByRoleId u->  u.roleId();
            case RoleRef.ByRoleCode u -> roleService.getRoleByCode(u.code()).getId();
        };
    }

    private Long requirePermissionId(@NonNull PermissionRef ref) {
        return switch (ref) {
            case PermissionRef.ById u->  u.permissionId();
            case PermissionRef.ByCode u -> permissionService.getPermissionByCode(u.code()).getId();
        };
    }

    @Override
    public List<RolePermissionRelVo> listRelByRoleId(Long roleId) {
        List<RolePermissionRel> list = this.lambdaQuery()
                .eq(RolePermissionRel::getRoleId, roleId)
                .list();
        BusinessAsserts.check(list.isEmpty(), AuthErrorCode.ROLE_NOT_BIND_ANY_PERMISSION);
        return rolePermissionRelConvert.toVoList(list);
    }

    @Override
    public PageResult<RolePermissionRelVo> pageQuery(RolePermissionRelPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<RolePermissionRel> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<RolePermissionRel> relPage = this.lambdaQuery()
                .eq(dto.getRoleId() != null, RolePermissionRel::getRoleId, dto.getRoleId())
                .eq(dto.getPermissionId() != null, RolePermissionRel::getPermissionId, dto.getPermissionId())
                .ge(dto.getCreateTimeStart() != null, RolePermissionRel::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, RolePermissionRel::getCreateTime, dto.getCreateTimeEnd())
                .page(page);
        List<RolePermissionRel> list = relPage.getRecords();
        List<RolePermissionRelVo> result = rolePermissionRelConvert.toVoList(list);
        return new PageResult<>(
                result,
                relPage.getCurrent(),
                relPage.getSize(),
                relPage.getTotal(),
                relPage.getPages(),
                relPage.getCurrent() == 0,
                relPage.getCurrent() == relPage.getTotal(),
                relPage.hasPrevious(),
                relPage.hasNext()
        );
    }
}