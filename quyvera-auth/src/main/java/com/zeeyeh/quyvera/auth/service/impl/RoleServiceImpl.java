package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.RoleConvert;
import com.zeeyeh.quyvera.auth.domain.Role;
import com.zeeyeh.quyvera.auth.dto.RoleCreateDto;
import com.zeeyeh.quyvera.auth.dto.RolePageQueryDto;
import com.zeeyeh.quyvera.auth.dto.RoleUpdateDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.RoleService;
import com.zeeyeh.quyvera.auth.mapper.RoleMapper;
import com.zeeyeh.quyvera.auth.vo.RoleVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 角色业务接口实现
 * @author Qinloren
 * @date 2026-11-29 15:52:08
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RoleConvert roleConvert;
    private final Snowflake snowflake;

    @PluginApi(value = "role.createRole", params = {"dto"})
    @Override
    public RoleVo createRole(RoleCreateDto dto) {
        BusinessAsserts.check(!this.isRoleCodeAvailable(dto.getRoleCode()), AuthErrorCode.ROLE_EXIST);
        Role role = roleConvert.toEntity(dto);
        role.setId(snowflake.nextId());
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        this.save(role);
        return roleConvert.toVo(role);
    }

    @PluginApi(value = "role.updateRole", params = {"roleId", "dto"})
    @Override
    public RoleVo updateRole(Long roleId, RoleUpdateDto dto) {
        Role role = this.getById(roleId);
        BusinessAsserts.check(role == null, AuthErrorCode.ROLE_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getRoleCode()), Role::getRoleCode, dto.getRoleCode())
                .set(StringUtils.isNotBlank(dto.getRoleName()), Role::getRoleName, dto.getRoleName())
                .set(StringUtils.isNotBlank(dto.getDescription()), Role::getDescription, dto.getDescription())
                .set(dto.getOrder() != null, Role::getOrder, dto.getOrder())
                .set(dto.getStatus() != null, Role::getStatus, dto.getStatus())
                .eq(Role::getId, roleId)
                .update();
        BusinessAsserts.check(!updated, AuthErrorCode.ROLE_UPDATE_FAILED);
        role = this.getById(roleId);
        return roleConvert.toVo(role);
    }

    @PluginApi(value = "role.getRoleById", params = {"roleId"})
    @Override
    public RoleVo getRoleById(Long roleId) {
        Role role = this.getById(roleId);
        BusinessAsserts.check(role == null, AuthErrorCode.ROLE_NOT_EXIST);
        return roleConvert.toVo(role);
    }

    @PluginApi(value = "role.getRoleByCode", params = {"code"})
    @Override
    public RoleVo getRoleByCode(String code) {
        Role role = this.lambdaQuery()
                .eq(Role::getRoleCode, code)
                .one();
        BusinessAsserts.check(role == null, AuthErrorCode.ROLE_NOT_EXIST);
        return roleConvert.toVo(role);
    }

    @PluginApi(value = "role.getRoleByName", params = {"name"})
    @Override
    public RoleVo getRoleByName(String name) {
        Role role = this.lambdaQuery()
                .eq(Role::getRoleName, name)
                .one();
        BusinessAsserts.check(role == null, AuthErrorCode.ROLE_NOT_EXIST);
        return roleConvert.toVo(role);
    }


    @PluginApi(value = "role.pageQuery", params = {"dto"})
    @Override
    public PageResult<RoleVo> pageQuery(RolePageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<Role> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<Role> rolePage = this.lambdaQuery()
                .eq(dto.getId() != null, Role::getId, dto.getId())
                .like(StringUtils.isNotBlank(dto.getRoleCode()), Role::getRoleCode, dto.getRoleCode())
                .like(StringUtils.isNotBlank(dto.getRoleName()), Role::getRoleName, dto.getRoleName())
                .like(StringUtils.isNotBlank(dto.getDescription()), Role::getDescription, dto.getDescription())
                .eq(dto.getOrder() != null, Role::getOrder, dto.getOrder())
                .eq(dto.getStatus() != null, Role::getStatus, dto.getStatus())
                .ge(dto.getCreateTimeStart() != null, Role::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, Role::getCreateTime, dto.getCreateTimeEnd())
                .ge(dto.getUpdateTimeStart() != null, Role::getUpdateTime, dto.getUpdateTimeStart())
                .le(dto.getUpdateTimeEnd() != null, Role::getUpdateTime, dto.getUpdateTimeEnd())
                .page(page);
        List<Role> list = rolePage.getRecords();
        List<RoleVo> result = roleConvert.toVoList(list);
        return new PageResult<>(
                result,
                rolePage.getCurrent(),
                rolePage.getSize(),
                rolePage.getTotal(),
                rolePage.getPages(),
                rolePage.getCurrent() == 0,
                rolePage.getCurrent() == rolePage.getTotal(),
                rolePage.hasPrevious(),
                rolePage.hasNext()
        );
    }

    @PluginApi(value = "role.updateStatus", params = {"roleId", "status"})
    @Override
    public void updateStatus(Long roleId, Boolean status) {
        BusinessAsserts.check(this.getById(roleId) == null, AuthErrorCode.ROLE_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(Role::getStatus, status)
                .eq(Role::getId, roleId)
                .update();
        BusinessAsserts.check(!updated, AuthErrorCode.ROLE_UPDATE_FAILED);
    }

    @PluginApi(value = "role.isRoleCodeAvailable", params = {"code"})
    @Override
    public boolean isRoleCodeAvailable(String code) {
        return !this.lambdaQuery()
                .eq(Role::getRoleCode, code)
                .exists();
    }
}