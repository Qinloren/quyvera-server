package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.PermissionConvert;
import com.zeeyeh.quyvera.auth.domain.Permission;
import com.zeeyeh.quyvera.auth.dto.PermissionCreateDto;
import com.zeeyeh.quyvera.auth.dto.PermissionPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.PermissionUpdateDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.PermissionService;
import com.zeeyeh.quyvera.auth.mapper.PermissionMapper;
import com.zeeyeh.quyvera.auth.vo.PermissionVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 权限业务接口实现
 * @author Qinloren
 * @date 2026-11-30 12:08:59
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private final PermissionConvert permissionConvert;
    private final Snowflake snowflake;

    public PermissionServiceImpl(PermissionConvert permissionConvert, Snowflake snowflake) {
        this.permissionConvert = permissionConvert;
        this.snowflake = snowflake;
    }

    @PluginApi(value = "permission.createPermission", params = {"dto"})
    @Override
    public PermissionVo createPermission(PermissionCreateDto dto) {
        Permission permission = permissionConvert.toEntity(dto);
        permission.setId(snowflake.nextId());
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        try {
            this.save(permission);
        } catch (DuplicateKeyException e) {
            throw new BusinessExceptions(AuthErrorCode.PERMISSION_ALREADY_EXIST);
        }
        return permissionConvert.toVo(permission);
    }

    @PluginApi(value = "permission.updatePermission", params = {"dto"})
    @Override
    public PermissionVo updatePermission(Long permissionId, PermissionUpdateDto dto) {
        Permission permission = this.getById(permissionId);
        BusinessAsserts.check(permission == null, AuthErrorCode.PERMISSION_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getPermissionName()), Permission::getPermissionName, dto.getPermissionName())
                .set(StringUtils.isNotBlank(dto.getPermissionCode()), Permission::getPermissionCode, dto.getPermissionCode())
                .set(dto.getParentId() != null, Permission::getParentId, dto.getParentId())
                .set(StringUtils.isNotBlank(dto.getDescription()), Permission::getDescription, dto.getDescription())
                .set(dto.getOrder() != null, Permission::getOrder, dto.getOrder())
                .set(dto.getStatus() != null, Permission::getStatus, dto.getStatus())
                .eq(Permission::getId, permissionId)
                .update();
        BusinessAsserts.check(!updated, AuthErrorCode.PERMISSION_UPDATE_FAILED);
        permission = this.getById(permissionId);
        return permissionConvert.toVo(permission);
    }

    @PluginApi(value = "permission.deletePermission", params = {"dto"})
    @Override
    public void deletePermission(Long permissionId) {
        BusinessAsserts.check(this.getById(permissionId) == null, AuthErrorCode.PERMISSION_NOT_EXIST);
        this.removeById(permissionId);
    }

    @PluginApi(value = "permission.getPermissionById", params = {"dto"})
    @Override
    public PermissionVo getPermissionById(Long permissionId) {
        Permission permission = this.getById(permissionId);
        BusinessAsserts.check(permission == null, AuthErrorCode.PERMISSION_NOT_EXIST);
        return permissionConvert.toVo(permission);
    }

    @PluginApi(value = "permission.getPermissionByCode", params = {"dto"})
    @Override
    public PermissionVo getPermissionByCode(String code) {
        Permission permission = this.lambdaQuery()
                .eq(Permission::getPermissionCode, code)
                .one();
        BusinessAsserts.check(permission == null, AuthErrorCode.PERMISSION_NOT_EXIST);
        return permissionConvert.toVo(permission);
    }

    @PluginApi(value = "permission.pageQuery", params = {"dto"})
    @Override
    public PageResult<PermissionVo> pageQuery(PermissionPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<Permission> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<Permission> permissionPage = this.lambdaQuery()
                .eq(dto.getId() != null, Permission::getId, dto.getId())
                .like(StringUtils.isNotBlank(dto.getPermissionName()), Permission::getPermissionName, dto.getPermissionName())
                .like(StringUtils.isNotBlank(dto.getPermissionCode()), Permission::getPermissionCode, dto.getPermissionCode())
                .eq(dto.getPermissionType() != null, Permission::getPermissionType, dto.getPermissionType())
                .eq(dto.getParentId() != null, Permission::getParentId, dto.getParentId())
                .like(StringUtils.isNotBlank(dto.getDescription()), Permission::getDescription, dto.getDescription())
                .eq(dto.getOrder() != null, Permission::getOrder, dto.getOrder())
                .eq(dto.getStatus() != null, Permission::getStatus, dto.getStatus())
                .ge(dto.getCreateTimeStart() != null, Permission::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, Permission::getCreateTime, dto.getCreateTimeEnd())
                .ge(dto.getUpdateTimeStart() != null, Permission::getUpdateTime, dto.getUpdateTimeStart())
                .le(dto.getUpdateTimeEnd() != null, Permission::getUpdateTime, dto.getUpdateTimeEnd())
                .page(page);
        List<Permission> list = permissionPage.getRecords();
        List<PermissionVo> result = permissionConvert.toVoList(list);
        return new PageResult<>(
                result,
                permissionPage.getCurrent(),
                permissionPage.getSize(),
                permissionPage.getTotal(),
                permissionPage.getPages(),
                permissionPage.getCurrent() == 0,
                permissionPage.getCurrent() == permissionPage.getTotal(),
                permissionPage.hasPrevious(),
                permissionPage.hasNext()
        );
    }

    @PluginApi(value = "permission.pageQueryTree", params = {"dto"})
    @Override
    public List<PermissionVo> pageQueryTree(PermissionPageQueryDto dto) {
        PageResult<PermissionVo> pageResult = this.pageQuery(dto);
        List<PermissionVo> list = pageResult.getResults();
        return buildPermissionTree(list);
    }

    /**
     * 构建权限树
     * @param permissions 权限列表
     * @return 权限树列表
     */
    private List<PermissionVo> buildPermissionTree(List<PermissionVo> permissions) {
        Map<Long, PermissionVo> permissionMap = permissions.stream()
                .peek(permission -> permission.setChildren(new ArrayList<>()))
                .collect(Collectors.toMap(PermissionVo::getId, Function.identity()));
        List<PermissionVo> tree = new ArrayList<>();
        for (PermissionVo permission : permissions) {
            Long parentId = permission.getParentId();
            if (parentId == null || parentId == 0L) {
                tree.add(permission);
                continue;
            }
            PermissionVo parent = permissionMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(permission);
            }
        }
        return tree;
    }

    @Override
    public Set<String> listPermissionCodesByRoleIds(Collection<Long> roleIds) {
        return Set.of();
    }
}