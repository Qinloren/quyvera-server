package com.zeeyeh.quyvera.user.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import com.zeeyeh.quyvera.user.convert.UserConvert;
import com.zeeyeh.quyvera.user.domain.User;
import com.zeeyeh.quyvera.user.dto.UserCreateDto;
import com.zeeyeh.quyvera.user.dto.UserPageQueryDto;
import com.zeeyeh.quyvera.user.dto.UserProfileCreateDto;
import com.zeeyeh.quyvera.user.dto.UserUpdateDto;
import com.zeeyeh.quyvera.user.enums.UserErrorCode;
import com.zeeyeh.quyvera.user.enums.UserStatus;
import com.zeeyeh.quyvera.user.mapper.UserMapper;
import com.zeeyeh.quyvera.user.service.UserProfileService;
import com.zeeyeh.quyvera.user.service.UserService;
import com.zeeyeh.quyvera.user.vo.UserVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 用户表业务接口实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserConvert userConvert;
    private final Snowflake snowflake;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileService userProfileService;

    public UserServiceImpl(UserConvert userConvert, Snowflake snowflake, PasswordEncoder passwordEncoder, UserProfileService userProfileService) {
        this.userConvert = userConvert;
        this.snowflake = snowflake;
        this.passwordEncoder = passwordEncoder;
        this.userProfileService = userProfileService;
    }

    @PluginApi(value = "user.createUser", params = {"dto"})
    @Override
    public UserVo createUser(UserCreateDto dto) {
        BusinessAsserts.check(!this.isUsernameAvailable(dto.getUsername()), UserErrorCode.USERNAME_EXIST);
        BusinessAsserts.check(!this.isEmailAvailable(dto.getEmail()), UserErrorCode.EMAIL_EXIST);
        BusinessAsserts.check(!this.isPhoneAvailable(dto.getPhone()), UserErrorCode.PHONE_EXIST);
        User user = userConvert.toEntity(dto);
        String encoded = passwordEncoder.encode(user.getPassword());
        user.setPassword(encoded);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setId(snowflake.nextId());
        this.save(user);
        userProfileService.createProfile(
                new UserProfileCreateDto(
                        user.getId(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );
        return userConvert.toVo(user);
    }


    @PluginApi(value = "user.updateUser", params = {"userId", "dto"})
    @Override
    public UserVo updateUser(Long userId, UserUpdateDto dto) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getUsername()), User::getUsername, dto.getUsername())
                .set(StringUtils.isNotBlank(dto.getEmail()), User::getEmail, dto.getEmail())
                .set(StringUtils.isNotBlank(dto.getPhone()), User::getPhone, dto.getPhone())
                .set(dto.getStatus() != null, User::getStatus, dto.getStatus())
                .eq(User::getId, userId)
                .update();
        if (!updated) {
            throw new BusinessExceptions(UserErrorCode.USER_UPDATE_FAILED);
        }
        user = this.getById(userId);
        return userConvert.toVo(user);
    }

    @PluginApi(value = "user.getUserById", params = {"userId"})
    @Override
    public UserVo getUserById(Long userId) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        return userConvert.toVo(user);
    }

    @PluginApi(value = "user.getUserByUsername", params = {"username"})
    @Override
    public UserVo getUserByUsername(String username) {
        User user = this.lambdaQuery()
                .eq(User::getUsername, username)
                .one();
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        return userConvert.toVo(user);
    }

    @PluginApi(value = "user.getUserByPhone", params = {"phone"})
    @Override
    public UserVo getUserByPhone(String phone) {
        User user = this.lambdaQuery()
                .eq(User::getPhone, phone)
                .one();
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        return userConvert.toVo(user);
    }

    @PluginApi(value = "user.getUserByEmail", params = {"email"})
    @Override
    public UserVo getUserByEmail(String email) {
        User user = this.lambdaQuery()
                .eq(User::getEmail, email)
                .one();
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        return userConvert.toVo(user);
    }

    @PluginApi(value = "user.listUserByIds", params = {"userIds"})
    @Override
    public List<UserVo> listUserByIds(Collection<Long> userIds) {
        return userConvert.toVoList(this.listByIds(userIds));
    }

    @PluginApi(value = "user.pageQuery", params = {"dto"})
    @Override
    public PageResult<UserVo> pageQuery(UserPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<User> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<User> userPage = this.lambdaQuery()
                .eq(dto.getId() != null, User::getId, dto.getId())
                .like(StringUtils.isNotBlank(dto.getUsername()), User::getUsername, dto.getUsername())
                .like(StringUtils.isNotBlank(dto.getPhone()), User::getPhone, dto.getPhone())
                .like(StringUtils.isNotBlank(dto.getEmail()), User::getEmail, dto.getEmail())
                .like(StringUtils.isNotBlank(dto.getPhone()), User::getPhone, dto.getPhone())
                .eq(dto.getStatus() != null, User::getStatus, dto.getStatus())
                .ge(dto.getLastLoginTimeStart() != null, User::getLastLoginTime, dto.getLastLoginTimeStart())
                .le(dto.getLastLoginTimeEnd() != null, User::getLastLoginTime, dto.getLastLoginTimeEnd())
                .ge(dto.getCreateTimeStart() != null, User::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, User::getCreateTime, dto.getCreateTimeEnd())
                .ge(dto.getUpdateTimeStart() != null, User::getUpdateTime, dto.getUpdateTimeStart())
                .le(dto.getUpdateTimeEnd() != null, User::getUpdateTime, dto.getUpdateTimeEnd())
                .page(page);
        List<User> list = userPage.getRecords();
        List<UserVo> result = userConvert.toVoList(list);
        return new PageResult<>(
                result,
                userPage.getCurrent(),
                userPage.getSize(),
                userPage.getTotal(),
                userPage.getPages(),
                userPage.getCurrent() == 0,
                userPage.getCurrent() == userPage.getTotal(),
                userPage.hasPrevious(),
                userPage.hasNext()
        );
    }

    @PluginApi(value = "user.verifyPassword", params = {"userId", "password"})
    @Override
    public boolean verifyPassword(Long userId, String password) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        return passwordEncoder.matches(password, user.getPassword());
    }

    @PluginApi(value = "user.updatePassword", params = {"userId", "oldPassword", "newPassword"})
    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, UserErrorCode.USER_NOT_EXIST);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessExceptions(UserErrorCode.USER_PASSWORD_ERROR);
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @PluginApi(value = "user.updateLastLogin", params = {"userId", "loginIp"})
    @Override
    public void updateLastLogin(Long userId, String loginIp) {
        BusinessAsserts.check(this.getById(userId) == null, UserErrorCode.USER_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(User::getLastLoginTime, LocalDateTime.now())
                .set(User::getLastLoginIp, loginIp)
                .eq(User::getId, userId)
                .update();
        if (updated) {
            throw new BusinessExceptions(UserErrorCode.USER_UPDATE_FAILED);
        }
    }

    @PluginApi(value = "user.updateStatus", params = {"userId", "status"})
    @Override
    public void updateStatus(Long userId, UserStatus status) {
        BusinessAsserts.check(this.getById(userId) == null, UserErrorCode.USER_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(User::getStatus, status)
                .eq(User::getId, userId)
                .update();
        if (!updated) {
            throw new BusinessExceptions(UserErrorCode.USER_UPDATE_FAILED);
        }
    }

    @PluginApi(value = "user.isUsernameAvailable", params = {"username"})
    @Override
    public boolean isUsernameAvailable(String username) {
        return !this.lambdaQuery()
                .eq(User::getUsername, username)
                .exists();
    }

    @PluginApi(value = "user.isPhoneAvailable", params = {"phone"})
    @Override
    public boolean isPhoneAvailable(String phone) {
        return !this.lambdaQuery()
                .eq(User::getPhone, phone)
                .exists();
    }

    @PluginApi(value = "user.isEmailAvailable", params = {"email"})
    @Override
    public boolean isEmailAvailable(String email) {
        return !this.lambdaQuery()
                .eq(User::getEmail, email)
                .exists();
    }
}




