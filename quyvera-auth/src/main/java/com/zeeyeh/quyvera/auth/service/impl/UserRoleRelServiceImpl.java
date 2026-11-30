package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.UserRoleRelConvert;
import com.zeeyeh.quyvera.auth.domain.RoleRef;
import com.zeeyeh.quyvera.auth.domain.UserRef;
import com.zeeyeh.quyvera.auth.domain.UserRoleRel;
import com.zeeyeh.quyvera.auth.dto.UserRoleRelPageQueryDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.RoleService;
import com.zeeyeh.quyvera.auth.service.UserRoleRelService;
import com.zeeyeh.quyvera.auth.mapper.UserRoleRelMapper;
import com.zeeyeh.quyvera.auth.vo.RoleVo;
import com.zeeyeh.quyvera.auth.vo.UserRoleRelVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.user.api.v1.GetUserByUsernameRequest;
import com.zeeyeh.quyvera.user.api.v1.UserInfo;
import com.zeeyeh.quyvera.user.api.v1.UserServiceGrpc;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户-角色关联表业务接口实现
* @author Qinloren
* @date 2026-11-29 15:52:08
*/
@Service
@RequiredArgsConstructor
public class UserRoleRelServiceImpl extends ServiceImpl<UserRoleRelMapper, UserRoleRel> implements UserRoleRelService {

    private final Snowflake snowflake;
    private final UserServiceGrpc.UserServiceBlockingStub userServiceStub;
    private final RoleService roleService;
    private final UserRoleRelConvert userRoleRelConvert;

    @Override
    public UserRoleRelVo bind(UserRef user, RoleRef role) {
        Long userId = requireUserId(user);
        Long roleId = requireRoleId(role);
        UserRoleRel userRoleRel = new UserRoleRel();
        userRoleRel.setId(snowflake.nextId());
        userRoleRel.setRoleId(roleId);
        userRoleRel.setUserId(userId);
        userRoleRel.setCreateTime(LocalDateTime.now());
        try {
            this.save(userRoleRel);
        } catch (DuplicateKeyException e) {
            throw new BusinessExceptions(AuthErrorCode.USER_ALREADY_BIND_ROLE);
        }
        return userRoleRelConvert.toVo(userRoleRel);
    }

    @Override
    public UserRoleRelVo unbind(UserRef user, RoleRef role) {
        Long userId = requireUserId(user);
        Long roleId = requireRoleId(role);
        Optional<UserRoleRel> relOptional = this.lambdaQuery()
                .eq(UserRoleRel::getUserId, userId)
                .eq(UserRoleRel::getRoleId, roleId)
                .oneOpt();
        BusinessAsserts.check(relOptional.isEmpty(), AuthErrorCode.USER_NOT_BIND_ROLE);
        UserRoleRel userRoleRel = relOptional.get();
        boolean removed = this.removeById(userRoleRel.getId());
        BusinessAsserts.check(!removed, AuthErrorCode.USER_UNBIND_ROLE_FAILED);
        return userRoleRelConvert.toVo(userRoleRel);
    }

    private Long requireUserId(@NonNull UserRef ref) {
        return switch (ref) {
            case UserRef.ByUserId u->  u.userId();
            case UserRef.ByUsername u -> userServiceStub.getUserByUsername(GetUserByUsernameRequest.newBuilder()
                    .setUsername(u.username())
                    .build())
                    .getUserId();
        };
    }

    private Long requireRoleId(@NonNull RoleRef ref) {
        return switch (ref) {
            case RoleRef.ByRoleId u->  u.roleId();
            case RoleRef.ByRoleCode u -> roleService.getRoleByCode(u.code()).getId();
        };
    }

    @Override
    public UserRoleRelVo getRelByUserId(Long userId) {
        Optional<UserRoleRel> relOptional = this.lambdaQuery()
                .eq(UserRoleRel::getUserId, userId)
                .oneOpt();
        BusinessAsserts.check(relOptional.isEmpty(), AuthErrorCode.USER_NOT_BIND_ANY_ROLE);
        UserRoleRel userRoleRel = relOptional.get();
        return userRoleRelConvert.toVo(userRoleRel);
    }

    @Override
    public PageResult<UserRoleRelVo> pageQuery(@NonNull UserRoleRelPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<UserRoleRel> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<UserRoleRel> relPage = this.lambdaQuery()
                .eq(dto.getUserId() != null, UserRoleRel::getUserId, dto.getUserId())
                .eq(dto.getRoleId() != null, UserRoleRel::getRoleId, dto.getRoleId())
                .ge(dto.getCreateTimeStart() != null, UserRoleRel::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, UserRoleRel::getCreateTime, dto.getCreateTimeEnd())
                .page(page);
        List<UserRoleRel> list = relPage.getRecords();
        List<UserRoleRelVo> result = userRoleRelConvert.toVoList(list);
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